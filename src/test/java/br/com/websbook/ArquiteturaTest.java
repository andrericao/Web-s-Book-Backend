package br.com.websbook;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(packages = "br.com.websbook", importOptions = ImportOption.DoNotIncludeTests.class)
class ArquiteturaTest {

    @ArchTest
    static final ArchRule DEPENDENCIAS_APONTAM_PARA_O_DOMINIO = layeredArchitecture()
            .consideringOnlyDependenciesInLayers()
            .withOptionalLayers(true)
            .layer("domain").definedBy("..domain..")
            .layer("application").definedBy("..application..")
            .layer("infrastructure").definedBy("..infrastructure..")
            .layer("interfaces").definedBy("..interfaces..")
            .whereLayer("application").mayOnlyBeAccessedByLayers("infrastructure", "interfaces")
            .whereLayer("infrastructure").mayNotBeAccessedByAnyLayer()
            .whereLayer("interfaces").mayNotBeAccessedByAnyLayer();

    @ArchTest
    static final ArchRule DOMINIO_NAO_CONHECE_SPRING_NEM_JPA = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat()
            .resideInAnyPackage("org.springframework..", "jakarta.persistence..", "org.hibernate..")
            .allowEmptyShould(true);
}
