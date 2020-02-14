package hu.blackbelt.judo.tatami.core.workflow.work;

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public abstract class AbstractTransformationWork implements Work {

    @NonNull
    protected final AbstractTransformationWorkConfiguration configuration;

    public abstract void execute() throws Exception;

    public String getName() {
        return this.getClass().getName() + " - " + configuration.getTransformationContext().getModelName();
    }

    public TransformationContext getTransformationContext() {
        return configuration.getTransformationContext();
    }

    public WorkReport call() {
        try {
            execute();
            return new DefaultWorkReport(WorkStatus.COMPLETED);
        } catch (Exception e) {
            return new DefaultWorkReport(WorkStatus.FAILED, e);
        }
    }

    protected Log getLog() {
        return getTransformationContext().getByClass(Log.class).orElseGet(() -> new Slf4jLog(log));
    }
}
