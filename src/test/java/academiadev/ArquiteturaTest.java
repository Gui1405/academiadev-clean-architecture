package academiadev;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

class ArquiteturaTest {

    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("academiadev");

    @Test
    void regraDaDependenciaApontaSoParaDentro() {
        layeredArchitecture()
                .consideringOnlyDependenciesInLayers()
                .layer("Domain").definedBy("academiadev.domain..")
                .layer("Application").definedBy("academiadev.application..")
                .layer("Infrastructure").definedBy("academiadev.infrastructure..")
                .layer("Main").definedBy("academiadev.main..")
                .whereLayer("Main").mayNotBeAccessedByAnyLayer()
                .whereLayer("Infrastructure").mayOnlyBeAccessedByLayers("Main")
                .whereLayer("Application").mayOnlyBeAccessedByLayers("Infrastructure", "Main")
                .whereLayer("Domain").mayOnlyBeAccessedByLayers("Application", "Infrastructure", "Main")
                .check(CLASSES);
    }

    @Test
    void dominioSoConheceOProprioDominioEAJavaPadrao() {
        classes().that().resideInAPackage("academiadev.domain..")
                .should().onlyDependOnClassesThat().resideInAnyPackage("academiadev.domain..", "java.lang..", "java.util..")
                .check(CLASSES);
    }

    @Test
    void aplicacaoNaoUsaReflectionNemConsole() {
        noClasses().that().resideInAPackage("academiadev.application..")
                .should().dependOnClassesThat().resideInAnyPackage("java.lang.reflect..", "java.io..")
                .check(CLASSES);
    }

    @Test
    void exportadorCsvSoEUsadoPelaInfraestruturaEPeloMain() {
        classes().that().haveSimpleName("GenericCsvExporter")
                .should().resideInAPackage("academiadev.infrastructure.utils")
                .andShould().onlyHaveDependentClassesThat().resideInAnyPackage("academiadev.infrastructure..", "academiadev.main..")
                .check(CLASSES);
    }

    @Test
    void repositoriosDaAplicacaoSaoInterfaces() {
        classes().that().resideInAPackage("academiadev.application.repositories")
                .should().beInterfaces()
                .check(CLASSES);
    }

    @Test
    void implementacoesEmMemoriaFicamNaPersistencia() {
        classes().that().haveSimpleNameEndingWith("EmMemoria")
                .should().resideInAPackage("academiadev.infrastructure.persistence")
                .check(CLASSES);
    }

    @Test
    void casosDeUsoRecebemTudoPeloConstrutor() {
        classes().that().haveSimpleNameEndingWith("UseCase")
                .should().resideInAPackage("academiadev.application.usecases")
                .andShould().haveOnlyFinalFields()
                .check(CLASSES);
    }
}
