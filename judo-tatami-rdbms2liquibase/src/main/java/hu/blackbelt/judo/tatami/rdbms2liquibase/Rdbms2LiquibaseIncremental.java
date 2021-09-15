package hu.blackbelt.judo.tatami.rdbms2liquibase;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.contexts.ProgramParameter;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.liquibase.runtime.LiquibaseModel;
import hu.blackbelt.judo.meta.rdbms.runtime.RdbmsModel;
import hu.blackbelt.judo.meta.rdbms.runtime.RdbmsUtils;
import lombok.Builder;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.epsilon.common.util.UriUtil;

import java.io.File;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;

import static hu.blackbelt.epsilon.runtime.execution.ExecutionContext.executionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.EglExecutionContext.eglExecutionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.EtlExecutionContext.etlExecutionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.ProgramParameter.programParameterBuilder;
import static hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext.wrappedEmfModelContextBuilder;
import static hu.blackbelt.judo.tatami.rdbms2liquibase.Rdbms2Liquibase.calculateRdbms2LiquibaseTransformationScriptURI;
import static java.util.Collections.singletonList;

@Slf4j
public class Rdbms2LiquibaseIncremental {

    private static final String BACKUP_PREFIX = "BACKUP";


    @Builder(builderMethodName = "rdbms2LiquibaseIncrementalParameter")
    public static final class Rdbms2LiquibaseIncrementalParameter {

        @NonNull
        RdbmsModel incrementalRdbmsModel;

        @NonNull
        LiquibaseModel dbCheckupLiquibaseModel;

        @NonNull
        LiquibaseModel dbBackupLiquibaseModel;

        @NonNull
        LiquibaseModel beforeIncrementalLiquibaseModel;

        @NonNull
        LiquibaseModel updateDataBeforeIncrementalLiquibaseModel;

        @NonNull
        LiquibaseModel incrementalLiquibaseModel;

        @NonNull
        LiquibaseModel updateDataAfterIncrementalLiquibaseModel;

        @NonNull
        LiquibaseModel afterIncrementalLiquibaseModel;

        @NonNull
        LiquibaseModel dbDropBackupLiquibaseModel;

        @Builder.Default
        Log log = new Slf4jLog(Rdbms2LiquibaseIncremental.log);

        @Builder.Default
        URI scriptUri = calculateRdbms2LiquibaseTransformationScriptURI();

        @NonNull
        String dialect;

        @NonNull
        String sqlOutput;

        @NonNull
        String sqlScriptPath;

        @Builder.Default
        String backupPrefix = BACKUP_PREFIX;

        @Builder.Default
        Boolean createTrace = false;

        @Builder.Default
        Boolean parallel = true;
    }

    public static Map<String, String> executeRdbms2LiquibaseIncrementalTransformation(Rdbms2LiquibaseIncremental.Rdbms2LiquibaseIncrementalParameter.Rdbms2LiquibaseIncrementalParameterBuilder builder) throws Exception {
        return executeRdbms2LiquibaseIncrementalTransformation(builder.build());
    }

    public static Map<String, String> executeRdbms2LiquibaseIncrementalTransformation(Rdbms2LiquibaseIncremental.Rdbms2LiquibaseIncrementalParameter parameter) throws Exception {

        Map<String, String> missingReviewScripts = new HashMap<>();

        // Execution context
        ExecutionContext executionContext = executionContextBuilder()
                .log(parameter.log)
                .resourceSet(parameter.incrementalRdbmsModel.getResourceSet())
                .injectContexts(ImmutableMap.of(
                        "rdbmsUtils", new RdbmsUtils(),
                        "missingReviewScripts", missingReviewScripts))
                .modelContexts(ImmutableList.of(
                        wrappedEmfModelContextBuilder()
                                .name("RDBMS")
                                .resource(parameter.incrementalRdbmsModel.getResource())
                                .build(),
                        wrappedEmfModelContextBuilder()
                                .name("DBCHECKUP")
                                .aliases(singletonList("LIQUIBASE"))
                                .resource(parameter.dbCheckupLiquibaseModel.getResource())
                                .build(),
                        wrappedEmfModelContextBuilder()
                                .name("DBBACKUP")
                                .aliases(singletonList("LIQUIBASE"))
                                .resource(parameter.dbBackupLiquibaseModel.getResource())
                                .build(),
                        wrappedEmfModelContextBuilder()
                                .name("BEFORE_INCREMENTAL")
                                .aliases(singletonList("LIQUIBASE"))
                                .resource(parameter.beforeIncrementalLiquibaseModel.getResource())
                                .build(),
                        wrappedEmfModelContextBuilder()
                                .name("DATA_UPDATE_BEFORE_INCREMENTAL")
                                .aliases(singletonList("LIQUIBASE"))
                                .resource(parameter.updateDataBeforeIncrementalLiquibaseModel.getResource())
                                .build(),
                        wrappedEmfModelContextBuilder()
                                .name("LIQUIBASE")
                                .resource(parameter.incrementalLiquibaseModel.getResource())
                                .build(),
                        wrappedEmfModelContextBuilder()
                                .name("AFTER_INCREMENTAL")
                                .aliases(singletonList("LIQUIBASE"))
                                .resource(parameter.afterIncrementalLiquibaseModel.getResource())
                                .build(),
                        wrappedEmfModelContextBuilder()
                                .name("DATA_UPDATE_AFTER_INCREMENTAL")
                                .aliases(singletonList("LIQUIBASE"))
                                .resource(parameter.updateDataAfterIncrementalLiquibaseModel.getResource())
                                .build(),
                        wrappedEmfModelContextBuilder()
                                .name("DBDROPBACKUP")
                                .aliases(singletonList("LIQUIBASE"))
                                .resource(parameter.dbDropBackupLiquibaseModel.getResource())
                                .build()))
                .build();

        // run the model / metadata loading
        executionContext.load();

        final ImmutableList<ProgramParameter> parameters = ImmutableList.of(
                programParameterBuilder().name("dialect").value(parameter.dialect).build(),
                programParameterBuilder().name("backupTableNamePrefix").value(parameter.backupPrefix).build(),
                programParameterBuilder().name("backupChangeSetNamePrefix").value(parameter.backupPrefix.toLowerCase()).build(),
                programParameterBuilder().name("sqlOutput").value(new File(parameter.sqlOutput).getAbsolutePath()).build(),
                programParameterBuilder().name("sqlScriptPath").value(parameter.sqlScriptPath).build()
        );

        // Transformation script
        executionContext.executeProgram(
                etlExecutionContextBuilder()
                        .source(UriUtil.resolve("rdbmsIncrementalToLiquibase.etl", parameter.scriptUri))
                        .parameters(parameters)
                        .parallel(parameter.parallel)
                        .build());

        // Generation script
        executionContext.executeProgram(
                eglExecutionContextBuilder()
                        .source(UriUtil.resolve("../generations/sql/main.egl", parameter.scriptUri))
                        .outputRoot(parameter.sqlOutput)
                        .parameters(parameters)
                        .parallel(parameter.parallel)
                        .build());

        executionContext.commit();
        executionContext.close();

        return missingReviewScripts;
    }

}
