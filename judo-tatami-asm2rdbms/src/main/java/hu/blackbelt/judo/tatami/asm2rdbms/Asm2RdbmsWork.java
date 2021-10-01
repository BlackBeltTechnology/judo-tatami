package hu.blackbelt.judo.tatami.asm2rdbms;

import static hu.blackbelt.judo.meta.rdbms.runtime.RdbmsModel.buildRdbmsModel;
import static hu.blackbelt.judo.meta.rdbmsDataTypes.support.RdbmsDataTypesModelResourceSupport.registerRdbmsDataTypesMetamodel;
import static hu.blackbelt.judo.meta.rdbmsNameMapping.support.RdbmsNameMappingModelResourceSupport.registerRdbmsNameMappingMetamodel;
import static hu.blackbelt.judo.meta.rdbmsRules.support.RdbmsTableMappingRulesModelResourceSupport.registerRdbmsTableMappingRulesMetamodel;
import static hu.blackbelt.judo.tatami.asm2rdbms.Asm2Rdbms.executeAsm2RdbmsTransformation;

import java.net.URI;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.rdbms.runtime.RdbmsModel;
import hu.blackbelt.judo.meta.rdbms.support.RdbmsModelResourceSupport;
import hu.blackbelt.judo.meta.rdbmsDataTypes.support.RdbmsDataTypesModelResourceSupport;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.ecore.EObject;

@Slf4j
public class Asm2RdbmsWork extends AbstractTransformationWork {

	public static final String ASM_VALIDATION_SCRIPT_URI = "asmValidationScriptUri";
	public static final String ASM_2_RDBMS_CREATE_TRACE = "Asm2RdbmsCreateTrace";
	public static final String MODEL_VERSION = "modelVersion";
	public static final String V1 = "1.0.0";

	final URI transformationScriptRoot;
	final URI modelRoot;
	
	private String dialect;

	public Asm2RdbmsWork(TransformationContext transformationContext, URI transformationScriptRoot, URI modelRoot, String dialect) {
		super(transformationContext);
		this.transformationScriptRoot = transformationScriptRoot;
		this.modelRoot = modelRoot;
		this.dialect = dialect;
	}

	public Asm2RdbmsWork(TransformationContext transformationContex, String dialect) {
		this(transformationContex, Asm2Rdbms.calculateAsm2RdbmsTransformationScriptURI(), Asm2Rdbms.calculateAsm2RdbmsModelURI(), dialect);
	}

	@Override
	public void execute() throws Exception {
		Optional<AsmModel> asmModel = getTransformationContext().getByClass(AsmModel.class);
		asmModel.orElseThrow(() -> new IllegalArgumentException("ASM Model does not found in transformation context"));

		String modelVersion = getTransformationContext().get(String.class, MODEL_VERSION).orElse(V1);

		RdbmsModel rdbmsModel = getTransformationContext().getByClass(RdbmsModel.class)
				.orElseGet(() -> buildRdbmsModel().version(modelVersion).name(asmModel.get().getName()).build());

		// The RDBMS model resources have to know the mapping models
		registerRdbmsNameMappingMetamodel(rdbmsModel.getResourceSet());
		registerRdbmsDataTypesMetamodel(rdbmsModel.getResourceSet());
		registerRdbmsTableMappingRulesMetamodel(rdbmsModel.getResourceSet());

		// Load mapping model

		getTransformationContext().put("rdbms:" + dialect, rdbmsModel);

		Boolean createTrace = getTransformationContext().get(Boolean.class, ASM_2_RDBMS_CREATE_TRACE).orElse(true);

		Asm2RdbmsTransformationTrace asm2RdbmsTransformationTrace = executeAsm2RdbmsTransformation(asmModel.get(),
				rdbmsModel, getTransformationContext().getByClass(Log.class).orElseGet(() -> new Slf4jLog(log)),
				transformationScriptRoot, modelRoot, dialect, createTrace);

		getTransformationContext().put("asm2rdbmstrace:" + dialect, asm2RdbmsTransformationTrace);

		RdbmsModelResourceSupport rdbmsModelResourceSupport = RdbmsModelResourceSupport.rdbmsModelResourceSupportBuilder()
				.resourceSet(rdbmsModel.getResourceSet())
				.build();
		rdbmsModelResourceSupport.getStreamOfRdbmsRdbmsModel().findFirst().get().setVersion(modelVersion);

	}
}
