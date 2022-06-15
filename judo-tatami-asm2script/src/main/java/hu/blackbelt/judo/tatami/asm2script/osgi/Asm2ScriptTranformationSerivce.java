package hu.blackbelt.judo.tatami.asm2script.osgi;

import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.measure.runtime.MeasureModel;
import hu.blackbelt.judo.meta.script.runtime.ScriptModel;
import hu.blackbelt.judo.tatami.asm2script.Asm2Script;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.osgi.service.component.annotations.Component;

import static hu.blackbelt.judo.tatami.asm2script.Asm2Script.executeAsm2Script;

@Component(immediate = true, service = Asm2ScriptTranformationSerivce.class)
@Slf4j
// TODO: Typo in class name
public class Asm2ScriptTranformationSerivce {

    public ScriptModel install(AsmModel asmModel, MeasureModel measureModel) {
        ScriptModel scriptModel = ScriptModel.buildScriptModel()
                .name(asmModel.getName())
                .version(asmModel.getVersion())
                .uri(URI.createURI("script:" + asmModel.getName() + ".model"))
                .checksum(asmModel.getChecksum())
                .tags(asmModel.getTags())
                .build();

        executeAsm2Script(Asm2Script.Asm2ScriptParameter.asm2ScriptParameter()
                .asmModel(asmModel)
                .measureModel(measureModel)
                .scriptModel(scriptModel));
        return scriptModel;
    }
}
