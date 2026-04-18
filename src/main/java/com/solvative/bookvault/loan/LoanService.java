package com.solvative.bookvault.loan;

import com.solvative.bookvault.book.Book;
import com.solvative.bookvault.book.BookRepository;
import com.solvative.bookvault.common.exception.BusinessRuleViolationException;
import com.solvative.bookvault.common.exception.ResourceNotFoundException;
import com.solvative.bookvault.loan.dto.BorrowLoanRequest;
import com.solvative.bookvault.loan.dto.LoanResponse;
import com.solvative.bookvault.member.Member;
import com.solvative.bookvault.member.MembershipStatus;
import com.solvative.bookvault.member.MemberRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final ApplicationEventPublisher eventPublisher;

    public LoanService(
            LoanRepository loanRepository,
            BookRepository bookRepository,
            MemberRepository memberRepository,
            ApplicationEventPublisher eventPublisher) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public LoanResponse borrowBook(BorrowLoanRequest request) {
        return borrowBook(request, false);
    }

    @Transactional
    LoanResponse borrowBook(BorrowLoanRequest request, boolean simulateFailure) {
        Book book = bookRepository.findById(request.bookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + request.bookId()));
        Member member = memberRepository.findById(request.memberId())
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + request.memberId()));

        if (member.getMembershipStatus() == MembershipStatus.SUSPENDED) {
            throw new BusinessRuleViolationException("Suspended members cannot borrow books");
        }
        if (book.getAvailableCopies() <= 0) {
            throw new BusinessRuleViolationException("No copies are currently available for this book");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        if (loanRepository.countByMemberIdAndStatus(member.getId(), LoanStatus.ACTIVE) >= 3) {
            throw new BusinessRuleViolationException("A member may not have more than 3 active loans");
        }
        if (simulateFailure) {
            throw new IllegalStateException("Simulated transactional failure");
        }

        Loan loan = new Loan();
        loan.setId(UUID.randomUUID());
        loan.setBook(book);
        loan.setMember(member);
        return toResponse(loanRepository.save(loan));
    }

    @Transactional
    public LoanResponse returnBook(UUID loanId, UUID requesterMemberId, boolean librarian) {
        Loan loan = getLoanEntity(loanId);
        if (!librarian && (requesterMemberId == null || !loan.getMember().getId().equals(requesterMemberId))) {
            throw new BusinessRuleViolationException("Members can only return their own books");
        }
        if (loan.getReturnedAt() != null) {
            throw new BusinessRuleViolationException("Loan has already been returned");
        }

        loan.setReturnedAt(LocalDateTime.now());
        loan.setStatus(LoanStatus.RETURNED);
        Book book = loan.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        return toResponse(loanRepository.save(loan));
    }

    @Transactional(readOnly = true)
    public Page<LoanResponse> getOverdueLoans(Pageable pageable) {
        return loanRepository.findByDueDateBeforeAndReturnedAtIsNull(LocalDateTime.now(), pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> getLoanHistory(UUID memberId) {
        return loanRepository.findByMemberIdOrderByBorrowedAtDesc(memberId).stream().map(this::toResponse).toList();
    }

    @Scheduled(cron = "${app.scheduling.overdue-scan-cron}")
    @Transactional
    public void markOverdueLoans() {
        List<Loan> overdueLoans = loanRepository.findByStatusAndDueDateBefore(LoanStatus.ACTIVE, LocalDateTime.now());
        overdueLoans.forEach(loan -> {
            loan.setStatus(LoanStatus.OVERDUE);
            eventPublisher.publishEvent(new OverdueLoanEvent(
                    loan.getId(),
                    loan.getMember().getId(),
                    loan.getBook().getTitle()));
        });
    }

    public Loan getLoanEntity(UUID id) {
        return loanRepository.findWithBookAndMemberById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found: " + id));
    }

    private LoanResponse toResponse(Loan loan) {
        return new LoanResponse(
                loan.getId(),
                loan.getBook().getId(),
                loan.getBook().getTitle(),
                loan.getMember().getId(),
                loan.getMember().getName(),
                loan.getBorrowedAt(),
                loan.getDueDate(),
                loan.getReturnedAt(),
                loan.getStatus());
    }
}
