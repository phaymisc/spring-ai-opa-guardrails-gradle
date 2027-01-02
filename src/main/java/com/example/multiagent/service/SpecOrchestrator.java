package com.example.multiagent.service;

import com.example.multiagent.agent.*;
import com.example.multiagent.model.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;


@Service
public class SpecOrchestrator {
    private static final Logger log = LoggerFactory.getLogger(SpecOrchestrator.class);

    private final TriageAgent triageAgent;
    private final AnalystAgent analystAgent;
    private final DatabaseAgent databaseAgent;
    private final SecurityAgent securityAgent;
    private final ReviewAgent reviewAgent;
    private final ArchitectAgent architectAgent;
    private final CsvExportService csvExportService;

    public SpecOrchestrator(
            TriageAgent triageAgent,
            AnalystAgent analystAgent,
            ArchitectAgent architectAgent,
            DatabaseAgent databaseAgent,
            SecurityAgent securityAgent,
            CsvExportService csvExportService,
            ReviewAgent  reviewAgent) {
        this.triageAgent = triageAgent;
        this.analystAgent = analystAgent;
        this.architectAgent = architectAgent;
        this.databaseAgent = databaseAgent;
        this.securityAgent = securityAgent;
        this.csvExportService = csvExportService;
        this.reviewAgent = reviewAgent;
    }

    public PipelineResult runWorkflow(String rawIdea) {
        log.info("=== [STEP 1: TRIAGE] Evaluating idea: '{}' ===", rawIdea);
        TriageDecision decision = triageAgent.evaluate(rawIdea);

        if (!decision.isValidRequest()) {
            log.warn("=== [STOPPED] Request rejected at triage ===");
            return new PipelineResult(decision, null, null);
        }

        log.info("=== [STEP 2: ANALYST] Drafting user stories... ===");
        UserStories stories = analystAgent.draftStories(rawIdea);

        // Save generated user stories to exports/user-stories-<timestamp>.csv
        csvExportService.exportUserStories(stories);

        // log.info("=== [STEP 3: ARCHITECT] Designing architecture... ===");
        // ArchitectureSpec spec = architectAgent.design(stories);

        
        // int maxRetries = 2;
        // for (int attempt = 1; attempt <= maxRetries; attempt++) {
        //     log.info("=== [STEP 3.5: REVIEW ATTEMPT {}] Auditing architecture... ===", attempt);
        //     ReviewFeedback feedback = reviewAgent.review(stories, spec);

        //     if (feedback.approved()) {
        //         log.info("=== [REVIEW PASSED] Architecture approved on attempt {} ===", attempt);
        //         break;
        //     }

        //     log.warn("=== [REVIEW REJECTED] Issues found: {} ===", feedback.issues());
        //     if (attempt < maxRetries) {
        //         spec = architectAgent.revise(stories, spec, feedback);
        //     }
        // }        
        //return new PipelineResult(decision, stories, spec);
        // 3. Parallel Fan-Out / Fan-In
        FullSpecReport initialReport = runParallelSpec(stories);

        // 4. Evaluator-Optimizer Critic Loop on the ArchitectureSpec
        ArchitectureSpec reviewedArch = refineArchitectureWithReview(stories, initialReport.architecture());

        // 3. Parallel Fan-Out / Fan-In
        //FullSpecReport fullSpec = runParallelSpec(stories);
        // Rebuild the final report with the approved ArchitectureSpec
        FullSpecReport finalReport = new FullSpecReport(
            reviewedArch,
            initialReport.security(),
            initialReport.database()
        );
        return new PipelineResult(decision, stories, finalReport);
        //return new PipelineResult(decision, stories, fullSpec);

    }
    // Inside SpecOrchestrator.java:
    private final ExecutorService virtualExecutor = Executors.newVirtualThreadPerTaskExecutor();

    public FullSpecReport runParallelSpec(UserStories stories) {
        log.info("=== [FAN-OUT] Running Architect, Security, and DB agents in parallel ===");

        CompletableFuture<ArchitectureSpec> archFuture =
            CompletableFuture.supplyAsync(() -> architectAgent.design(stories), virtualExecutor);

        CompletableFuture<SecurityReview> securityFuture =
            CompletableFuture.supplyAsync(() -> securityAgent.assess(stories), virtualExecutor);

        CompletableFuture<DatabaseDesign> dbFuture =
            CompletableFuture.supplyAsync(() -> databaseAgent.modelSchema(stories), virtualExecutor);

        // Fan-In: Wait for all three specialists to finish
        CompletableFuture.allOf(archFuture, securityFuture, dbFuture).join();

        log.info("=== [FAN-IN] All parallel agents completed ===");
        return new FullSpecReport(
            archFuture.join(),
            securityFuture.join(),
            dbFuture.join()
        );
    }

    private ArchitectureSpec refineArchitectureWithReview(UserStories stories, ArchitectureSpec currentSpec) {
        int maxRetries = 2;
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            log.info("=== [STEP 4: REVIEW ATTEMPT {}] Auditing architecture... ===", attempt);
            ReviewFeedback feedback = reviewAgent.review(stories, currentSpec);

            if (feedback.approved()) {
                log.info("=== [REVIEW PASSED] Architecture approved on attempt {} ===", attempt);
                return currentSpec;
            }

            log.warn("=== [REVIEW REJECTED] Issues found: {} ===", feedback.issues());
            if (attempt < maxRetries) {
                currentSpec = architectAgent.revise(stories, currentSpec, feedback);
            }
        }
        return currentSpec;
    }
}
