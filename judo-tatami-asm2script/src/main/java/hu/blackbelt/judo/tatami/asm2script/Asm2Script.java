package hu.blackbelt.judo.tatami.asm2script;

import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.measure.runtime.MeasureModel;
import hu.blackbelt.judo.meta.measure.support.MeasureModelResourceSupport;
import hu.blackbelt.judo.meta.script.builder.jcl.JclExtractor;
import hu.blackbelt.judo.meta.script.builder.jcl.asm.AsmJclExtractor;
import hu.blackbelt.judo.meta.script.runtime.ScriptModel;
import lombok.Builder;
import lombok.NonNull;
import org.eclipse.emf.ecore.resource.ResourceSet;

public class Asm2Script {

    @Builder(builderMethodName = "asm2ScriptParameter")
    public static final class Asm2ScriptParameter {
        @NonNull
        AsmModel asmModel;

        MeasureModel measureModel;

        @NonNull
        ScriptModel scriptModel;
    }

    public static void executeAsm2Script(Asm2ScriptParameter.Asm2ScriptParameterBuilder builder) {
        executeAsm2Script(builder.build());
    }

    public static void executeAsm2Script(Asm2ScriptParameter parameter) {
        ResourceSet measureResourceSet;
        if (parameter.measureModel == null) {
            measureResourceSet = MeasureModelResourceSupport.createMeasureResourceSet();
        } else  {
            measureResourceSet = parameter.measureModel.getResourceSet();
        }

        JclExtractor jclExtractor = new AsmJclExtractor(parameter.asmModel.getResourceSet(),
                measureResourceSet,
                parameter.scriptModel.getResourceSet());
        jclExtractor.extractScripts();
    }

}


