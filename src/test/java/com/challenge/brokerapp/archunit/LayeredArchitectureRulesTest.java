package com.challenge.brokerapp.archunit;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import org.springframework.web.bind.annotation.RestController;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "com.challenge.brokerapp", importOptions = ImportOption.DoNotIncludeTests.class)
class LayeredArchitectureTest {

    @ArchTest
    static final ArchRule controllersShouldBeAnnotated =
            classes()
                    .that().resideInAPackage("..api.controller..")
                    .should().beAnnotatedWith(RestController.class);
    @ArchTest
    static final ArchRule domainShouldBeDependOnDto =
            noClasses().that().resideInAPackage("..domain..").should().dependOnClassesThat().resideInAnyPackage("..dto..");
    @ArchTest
    static final ArchRule servicesShouldOnlyAccessDomainAndRepository = classes()
            .that().resideInAPackage("..application.service..")
            .should().onlyDependOnClassesThat()
            .resideInAnyPackage(
                    "..domain..",
                    "..infrastructure.repository..",
                    "java..",
                    "javax..",
                    "jakarta..",
                    "org.springframework.."
            )
            .allowEmptyShould(true);
}
