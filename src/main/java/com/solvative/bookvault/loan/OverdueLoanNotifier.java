package com.solvative.bookvault.loan;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class OverdueLoanNotifier {

    private static final Logger LOGGER = LoggerFactory.getLogger(OverdueLoanNotifier.class);

    @Async
    @EventListener
    public void onOverdueLoan(OverdueLoanEvent event) {
        LOGGER.info("Notification sent for overdue loan {} to member {} for book {}",
                event.loanId(), event.memberId(), event.bookTitle());
    }
}
