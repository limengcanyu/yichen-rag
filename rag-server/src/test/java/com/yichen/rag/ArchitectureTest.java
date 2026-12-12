package com.yichen.rag;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * 模块边界测试。
 *
 * <p>规则随模块增加而扩展：目前约束「common 不得依赖启动类」与「包切片无环」。 新增模块时必须在这里补一条依赖方向规则，否则视为未完成。
 */
@AnalyzeClasses(packages = "com.yichen.rag", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule common_should_not_depend_on_application_entry =
            noClasses()
                    .that()
                    .resideInAPackage("com.yichen.rag.common..")
                    .should()
                    .dependOnClassesThat()
                    .haveSimpleName("RagApplication");

    @ArchTest
    static final ArchRule packages_should_be_free_of_cycles =
            slices().matching("com.yichen.rag.(*)..").should().beFreeOfCycles();
}
