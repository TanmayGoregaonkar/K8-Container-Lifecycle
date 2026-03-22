package com.k8.scanjobadministratorservice.controller;

import com.k8.scanjobadministratorservice.service.JobCreatorService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/scan")
public class ScanController {

    private final JobCreatorService jobService;

    public ScanController(JobCreatorService jobService) {
        this.jobService = jobService;
    }

    @PostMapping
    public String startScan() {

        String jobName = jobService.createJob();

        return "Job created: " + jobName;
    }
}
