package com.solvative.bookvault.member;

import com.solvative.bookvault.common.exception.BusinessRuleViolationException;
import com.solvative.bookvault.common.exception.ResourceNotFoundException;
import com.solvative.bookvault.member.dto.MemberRequest;
import com.solvative.bookvault.member.dto.MemberResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MemberService {

    private final MemberRepository memberRepository;
    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> getMembers() {
        return memberRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public MemberResponse getMember(UUID id) {
        return toResponse(getMemberEntity(id));
    }

    @Transactional
    public MemberResponse createMember(MemberRequest request) {
        if (memberRepository.existsByEmail(request.email())) {
            throw new BusinessRuleViolationException("A member with this email already exists");
        }

        Member member = new Member();
        member.setId(UUID.randomUUID());
        updateMember(member, request);
        return toResponse(memberRepository.save(member));
    }

    @Transactional
    public MemberResponse updateMember(UUID id, MemberRequest request) {
        if (memberRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new BusinessRuleViolationException("A member with this email already exists");
        }
        Member member = getMemberEntity(id);
        updateMember(member, request);
        return toResponse(memberRepository.save(member));
    }

    @Transactional
    public void deleteMember(UUID id) {
        memberRepository.delete(getMemberEntity(id));
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> searchMembers(String query) {
        return memberRepository.searchByNameOrEmail(query).stream().map(this::toResponse).toList();
    }

    public Member getMemberEntity(UUID id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + id));
    }

    private void updateMember(Member member, MemberRequest request) {
        member.setEmail(request.email());
        member.setName(request.name());
        member.setMembershipStatus(request.membershipStatus());
    }

    private MemberResponse toResponse(Member member) {
        return new MemberResponse(
                member.getId(),
                member.getEmail(),
                member.getName(),
                member.getMembershipStatus(),
                member.getJoinedAt());
    }
}
