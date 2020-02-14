package hu.blackbelt.judo.tatami.core.workflow.work;

import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;

import java.io.File;
import java.net.URI;

@Getter
@Builder
public class AbstractTransformationWorkConfiguration {
    @NonNull
    TransformationContext transformationContext;

    URI transformationScriptRoot;

    @NonNull
    final boolean validate;

    @NonNull
    final boolean saveOutputModel;

    final boolean deleteOutputModelOnExit;

    final File targetDirectory;
}
