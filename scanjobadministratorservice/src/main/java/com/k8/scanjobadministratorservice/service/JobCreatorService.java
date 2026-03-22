package com.k8.scanjobadministratorservice.service;

import io.fabric8.kubernetes.api.model.batch.v1.*;
import io.fabric8.kubernetes.client.*;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class JobCreatorService {

    public String createJob() {

        KubernetesClient client = new KubernetesClientBuilder().build();

        String jobName = "scan-job-" + UUID.randomUUID().toString().substring(0,5);

        Job job = new JobBuilder()
                .withNewMetadata()
                .withName(jobName)
                .endMetadata()
                .withNewSpec()
                .withNewTemplate()
                .withNewMetadata()
                .addToLabels("job", jobName)
                .endMetadata()
                .withNewSpec()

                // 🔹 INIT CONTAINERS
                .addNewInitContainer()
                .withName("init-alpine")
                .withImage("alpine")
                .withImagePullPolicy("IfNotPresent")
                .withCommand("sh", "-c", "echo 'Init Alpine'; sleep 5")
                .endInitContainer()

                .addNewInitContainer()
                .withName("init-busybox")
                .withImage("busybox")
                .withImagePullPolicy("IfNotPresent")
                .withCommand("sh", "-c", "echo 'Init Busybox'; sleep 5")
                .endInitContainer()

                // 🔹 MAIN CONTAINERS
                .addNewContainer()
                .withName("service-nginx")
                .withImage("nginx")
                .withImagePullPolicy("IfNotPresent")
                .withCommand("sh", "-c", "echo 'Nginx running'; sleep 20")
                .endContainer()

                .addNewContainer()
                .withName("service-redis")
                .withImage("redis")
                .withImagePullPolicy("IfNotPresent")
                .withCommand("sh", "-c", "echo 'Redis running'; sleep 20")
                .endContainer()

                .addNewContainer()
                .withName("service-httpd")
                .withImage("httpd")
                .withImagePullPolicy("IfNotPresent")
                .withCommand("sh", "-c", "echo 'HTTPD running'; sleep 20")
                .endContainer()

                .addNewContainer()
                .withName("service-ubuntu")
                .withImage("ubuntu")
                .withImagePullPolicy("IfNotPresent")
                .withCommand("sh", "-c", "echo 'Ubuntu running'; sleep 20")
                .endContainer()

                .withRestartPolicy("Never")
                .endSpec()
                .endTemplate()
                .withBackoffLimit(1)
                .endSpec()
                .build();

        client.batch().v1().jobs().inNamespace("scanjobs").resource(job).create();

        return jobName;
    }
}
