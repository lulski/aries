package com.lulski.aries;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

/**
 * Verifies the Spring Modulith structure: no cycles between modules and no
 * access into another module's internal packages.
 */
class ModularityTests {

    private final ApplicationModules modules = ApplicationModules.of(AriesApplication.class);

    @Test
    void verifiesModularStructure() {
        modules.verify();
    }

    /** Writes PlantUML diagrams and module canvases to build/spring-modulith-docs. */
    @Test
    void writesDocumentation() {
        new Documenter(modules)
                .writeModulesAsPlantUml()
                .writeIndividualModulesAsPlantUml()
                .writeModuleCanvases();
    }
}
