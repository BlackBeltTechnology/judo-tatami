package hu.blackbelt.judo.tatami.workflow;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;

import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

import static hu.blackbelt.judo.tatami.asm2jaxrsapi.Asm2JAXRSAPI.calculateAsm2JaxrsapiTemplateScriptURI;
import static hu.blackbelt.judo.tatami.asm2openapi.Asm2OpenAPI.calculateAsm2OpenapiTransformationScriptURI;
import static hu.blackbelt.judo.tatami.asm2rdbms.Asm2Rdbms.calculateAsm2RdbmsModelURI;
import static hu.blackbelt.judo.tatami.asm2rdbms.Asm2Rdbms.calculateAsm2RdbmsTransformationScriptURI;
import static hu.blackbelt.judo.tatami.asm2sdk.Asm2SDK.calculateAsm2SDKTemplateScriptURI;
import static hu.blackbelt.judo.tatami.esm2psm.Esm2Psm.calculateEsm2PsmTransformationScriptURI;
import static hu.blackbelt.judo.tatami.psm2asm.Psm2Asm.calculatePsm2AsmTransformationScriptURI;
import static hu.blackbelt.judo.tatami.psm2measure.Psm2Measure.calculatePsm2MeasureTransformationScriptURI;
import static hu.blackbelt.judo.tatami.rdbms2liquibase.Rdbms2Liquibase.calculateRdbms2LiquibaseTransformationScriptURI;

@Builder(builderMethodName = "defaultWorkflowSetupParameters")
@Getter
public class DefaultWorkflowSetupParameters {

	/**
	 * When PsmModel is defined psmModelURI is ignored.
	 */
	private PsmModel psmModel;
	
	private URI psmModelSourceURI;

	/**
	 * When EsmModel is defined esmModelURI is ignored.
	 */
	private EsmModel esmModel;

	private URI esmModelSourceURI;

	private URI esm2PsmModelTransformationScriptURI;

	@NonNull
	private URI psm2AsmModelTransformationScriptURI;

	@NonNull
	private URI asm2OpenapiModelTransformationScriptURI;

	@NonNull
	private URI psm2MeasureModelTransformationScriptURI;

	@NonNull
	private URI asm2RdbmsModelTransformationScriptURI;

	@NonNull
	private URI asm2RdbmsModelTransformationModelURI;

	@NonNull
	private URI rdbms2LiquibaseModelTransformationScriptURI;
	
	@NonNull
	private URI asm2sdkModelTransformationScriptURI;
	
	@NonNull
	private URI asm2jaxrsapiModelTransformationScriptURI;

	@NonNull
	private String modelName;

	@NonNull
	private List<String> dialectList;

	@Builder.Default
	private Boolean ignoreEsm2Psm = false;

	@Builder.Default
	private Boolean ignorePsm2Asm = false;

	@Builder.Default
	private Boolean ignorePsm2Measure = false;

	@Builder.Default
	private Boolean ignoreAsm2Openapi = false;

	@Builder.Default
	private Boolean ignoreAsm2Rdbms = false;

	@Builder.Default
	private Boolean ignoreRdbms2Liquibase = false;

	@Builder.Default
	private Boolean ignoreAsm2sdk = false;

	@Builder.Default
	private Boolean ignoreAsm2jaxrsapi = false;

	@Builder.Default
	private Boolean ignoreAsm2Expression = false;

	@Builder.Default
	private Boolean ignoreAsm2Script = false;

	@Builder.Default
	private Boolean ignoreScript2Operation = false;

	@Builder.Default
	private Boolean validateModels = false;

	@Builder.Default
	private Boolean saveModels = false;

	@Builder.Default
	private Boolean deleteSavedModelsOnExit = false;

	private File targetDirectory;

	public static DefaultWorkflowSetupParametersBuilder addTransformerCalculatedUris(DefaultWorkflowSetupParametersBuilder builder) throws URISyntaxException {
		return builder
				.esm2PsmModelTransformationScriptURI(calculateEsm2PsmTransformationScriptURI())
				.psm2AsmModelTransformationScriptURI(calculatePsm2AsmTransformationScriptURI())
				.psm2MeasureModelTransformationScriptURI(calculatePsm2MeasureTransformationScriptURI())
				.asm2jaxrsapiModelTransformationScriptURI(calculateAsm2JaxrsapiTemplateScriptURI())
				.asm2OpenapiModelTransformationScriptURI(calculateAsm2OpenapiTransformationScriptURI())
				.asm2RdbmsModelTransformationModelURI(calculateAsm2RdbmsModelURI())
				.asm2RdbmsModelTransformationScriptURI(calculateAsm2RdbmsTransformationScriptURI())
				.asm2sdkModelTransformationScriptURI(calculateAsm2SDKTemplateScriptURI())
				.rdbms2LiquibaseModelTransformationScriptURI(calculateRdbms2LiquibaseTransformationScriptURI());
	}


}
