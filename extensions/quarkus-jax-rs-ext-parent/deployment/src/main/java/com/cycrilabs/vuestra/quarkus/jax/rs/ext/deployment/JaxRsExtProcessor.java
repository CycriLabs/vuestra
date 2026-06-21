package com.cycrilabs.vuestra.quarkus.jax.rs.ext.deployment;

import org.jboss.jandex.IndexView;

import io.quarkus.deployment.annotations.BuildProducer;
import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.builditem.CombinedIndexBuildItem;
import io.quarkus.deployment.builditem.FeatureBuildItem;
import io.quarkus.deployment.builditem.IndexDependencyBuildItem;
import io.quarkus.deployment.builditem.nativeimage.ReflectiveClassBuildItem;

public class JaxRsExtProcessor {
    private static final String FEATURE = "quarkus-jax-rs-ext";

    @BuildStep
    FeatureBuildItem feature() {
        return new FeatureBuildItem(FEATURE);
    }

    @BuildStep
    void reflectiveClass(final BuildProducer<ReflectiveClassBuildItem> reflectiveClass,
            final CombinedIndexBuildItem combinedIndex) {
        final IndexView index = combinedIndex.getIndex();
        reflectiveClass.produce(
                ReflectiveClassBuildItem.builder(
                                index.getKnownClasses().stream()
                                        .map(ci -> ci.name().toString())
                                        .filter(n -> n.startsWith("com.cycrilabs.vuestra.jax.rs.ext"))
                                        .toArray(String[]::new))
                        .methods()
                        .fields()
                        .build());
    }

    @BuildStep
    IndexDependencyBuildItem registerDependencyForIndex() {
        return new IndexDependencyBuildItem("com.cycrilabs.vuestra", "jax-rs-ext");
    }
}
