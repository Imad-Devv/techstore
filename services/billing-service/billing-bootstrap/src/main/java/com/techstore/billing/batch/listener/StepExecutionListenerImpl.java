package com.techstore.billing.batch.listener;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.stereotype.Component;

/**
 * Listener for Step lifecycle events
 * Logs step start, completion, and metrics
 */
@Slf4j
@Component
public class StepExecutionListenerImpl implements StepExecutionListener {

    @Override
    public void beforeStep(StepExecution stepExecution) {
        log.info("┌─────────────────────────────────────────────────────────────┐");
        log.info("│  ▶  Starting Step: {}", String.format("%-43s", stepExecution.getStepName()) + "│");
        log.info("└─────────────────────────────────────────────────────────────┘");
    }

    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        long readCount = stepExecution.getReadCount();
        long writeCount = stepExecution.getWriteCount();
        long skipCount = stepExecution.getSkipCount();
        long filterCount = stepExecution.getFilterCount();

        log.info("┌─────────────────────────────────────────────────────────────┐");
        log.info("│   Step Completed: {}", String.format("%-41s", stepExecution.getStepName()) + "│");
        log.info("├─────────────────────────────────────────────────────────────┤");
        log.info("│    Read Count: {}", String.format("%-45s", readCount) + "│");
        log.info("│    Write Count: {}", String.format("%-44s", writeCount) + "│");
        log.info("│    Filter Count: {}", String.format("%-43s", filterCount) + "│");
        log.info("│    Skip Count: {}", String.format("%-45s", skipCount) + "│");
        log.info("│    Status: {}", String.format("%-49s", stepExecution.getExitStatus().getExitCode()) + "│");
        log.info("└─────────────────────────────────────────────────────────────┘");

        return stepExecution.getExitStatus();
    }
}