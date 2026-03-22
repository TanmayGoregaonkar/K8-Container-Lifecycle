package com.k8.scanjobadministratorservice.service;

import io.fabric8.kubernetes.api.model.apps.DaemonSet;
import io.fabric8.kubernetes.api.model.apps.DaemonSetBuilder;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientBuilder;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

@Service
public class ImagePrePullerService {

    private static final String NAMESPACE = "scanjobs";
    private static final String DAEMONSET_NAME = "image-prepuller";

    @PostConstruct
    public void init() {
        createOrUpdateDaemonSet();
    }

    private void createOrUpdateDaemonSet() {

        try (KubernetesClient client = new KubernetesClientBuilder().build()) {

            DaemonSet ds = new DaemonSetBuilder()
                    .withNewMetadata()
                    .withName("image-prepuller")
                    .withNamespace("scanjobs")
                    .endMetadata()
                    .withNewSpec()
                    .withNewSelector()
                    .addToMatchLabels("app", "prepuller")
                    .endSelector()
                    .withNewTemplate()
                    .withNewMetadata()
                    .addToLabels("app", "prepuller")
                    .endMetadata()
                    .withNewSpec()

                    // 🔹 INIT CONTAINERS → pull ALL images
                    .addNewInitContainer()
                    .withName("pull-alpine")
                    .withImage("alpine")
                    .withCommand("sh", "-c", "echo pulling alpine")
                    .endInitContainer()

                    .addNewInitContainer()
                    .withName("pull-busybox")
                    .withImage("busybox")
                    .withCommand("sh", "-c", "echo pulling busybox")
                    .endInitContainer()

                    .addNewInitContainer()
                    .withName("pull-nginx")
                    .withImage("nginx")
                    .withCommand("sh", "-c", "echo pulling nginx")
                    .endInitContainer()

                    .addNewInitContainer()
                    .withName("pull-redis")
                    .withImage("redis")
                    .withCommand("sh", "-c", "echo pulling redis")
                    .endInitContainer()

                    .addNewInitContainer()
                    .withName("pull-httpd")
                    .withImage("httpd")
                    .withCommand("sh", "-c", "echo pulling httpd")
                    .endInitContainer()

                    .addNewInitContainer()
                    .withName("pull-ubuntu")
                    .withImage("ubuntu")
                    .withCommand("sh", "-c", "echo pulling ubuntu")
                    .endInitContainer()

                    // 🔹 Keep pod alive
                    .addNewContainer()
                    .withName("pause")
                    .withImage("registry.k8s.io/pause:3.9")
                    .endContainer()

                    .endSpec()
                    .endTemplate()
                    .endSpec()
                    .build();

            client.apps()
                    .daemonSets()
                    .inNamespace("scanjobs")
                    .resource(ds)
                    .createOrReplace();

            System.out.println("✅ DaemonSet updated with multi-image prepull");

        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
}