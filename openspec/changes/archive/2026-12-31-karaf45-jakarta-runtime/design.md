## Context

Part of feature: **karaf45-jakarta-runtime**

## Upstream Changes

## Upstream Module Changes

### cxf-jaxrs-application-manager

**API Surface:**

- `src/main/java/hu/blackbelt/jaxrs/CxfServerManager.java: public void startApplication(final Long applicationId, final Application application, final Bundle registeringBundle, final List<Object> providers)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: public class BundleDelegatingClassLoader extends ClassLoader`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: public Bundle getBundle()`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: public void bundleChanged(BundleEvent event)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: public Object load(ClassLoader cl, Bus b)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: public Extension cloneNoObject()`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: public class CxfOsgiActivator implements BundleActivator`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: public void start(BundleContext context)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: public void stop(BundleContext context)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: public void removedService(ServiceReference<HttpService> reference, HttpService service)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: public void modifiedService(ServiceReference<HttpService> reference, HttpService service)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: public HttpService addingService(ServiceReference<HttpService> reference)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/ServletExporter.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/ServletExporter.java: public void updated(Dictionary properties) throws ConfigurationException`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public class CxfServerManagerTest`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void setUp() throws Exception`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public Bus getBus()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void tearDown()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void usesBundleThatRegisteredTheApplication()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void usesBundleOfApplicationClassWhenServiceIsAlreadyUnregistered()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void keepsBundleOnRestart()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public Map<String, Object> getProperties()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public String get()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public Bundle getBundle()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`


**Files changed:** 27

- `AGENTS.md`

- `CHANGELOG.md`

- `README.md`

- `examples/echo/Echo.java`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/application-management/spec.md`

- `.../specs/cxf-server/spec.md`

- `.../specs/providers/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`

- `.../hu/blackbelt/jaxrs/ApplicationManager.java`

- `.../java/hu/blackbelt/jaxrs/ApplicationStore.java`

- `.../java/hu/blackbelt/jaxrs/CxfServerManager.java`

- `.../java/hu/blackbelt/jaxrs/ServerManager.java`

- `.../hu/blackbelt/jaxrs/SharedProviderStore.java`

- `.../jaxrs/application/BasicApplication.java`

- `.../jaxrs/osgi/BundleDelegatingClassLoader.java`


### karaf-features


**Files changed:** 20

- `AGENTS.md`

- `karaf-features-apache-arrow/pom.xml`

- `.../src/main/feature/feature.xml`

- `karaf-features-common/pom.xml`

- `karaf-features-common/src/main/feature/feature.xml`

- `karaf-features-eclipse-emf/pom.xml`

- `karaf-features-google/pom.xml`

- `karaf-features-google/src/main/feature/feature.xml`

- `karaf-features-jackson/pom.xml`

- `.../src/main/feature/feature.xml`

- `karaf-features-jasperreports/pom.xml`

- `karaf-features-jxls/pom.xml`

- `.../src/main/feature/feature.xml`

- `karaf-features-xdocreport/pom.xml`

- `.../src/main/feature/feature.xml`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`


### mapper


**Files changed:** 10

- `AGENTS.md`

- `README.md`

- `.../blackbelt/mapper/itest/CoercerServiceTest.java`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../karaf45-jakarta-runtime/specs/features/spec.md`

- `.../specs/mapper-itest/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`


### openapi-generator-cxf-jaxrs-client-osgi-ds

**API Surface:**

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public class JakartaOutputTest`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public static final TemporaryFolder OUTPUT = new TemporaryFolder()`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public static void generate()`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public void generatedFilesDoNotUseOldApis()`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public void generatedCodeUsesJakarta()`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public void generatedPomTargetsCxf4()`


**Files changed:** 17

- `AGENTS.md`

- `README.md`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../karaf45-jakarta-runtime/specs/codegen/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`

- `.../codegen/JavaCXFClientOsgiDsCodegen.java`

- `.../resources/JavaJaxRS/cxf/osgi/ds/api.mustache`

- `.../JavaJaxRS/cxf/osgi/ds/api_test.mustache`

- `.../resources/JavaJaxRS/cxf/osgi/ds/model.mustache`

- `.../cxf/osgi/ds/modelServiceActivator.mustache`

- `.../resources/JavaJaxRS/cxf/osgi/ds/pojo.mustache`

- `.../resources/JavaJaxRS/cxf/osgi/ds/pom.mustache`

- `.../hu/blackbelt/openapi/JakartaOutputTest.java`


### osgi-asciidoc-converter


**Files changed:** 8

- `AGENTS.md`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../karaf45-jakarta-runtime/specs/itest/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`


### osgi-configuration-mapper

**API Surface:**

- `src/test/java/hu/blackbelt/configuration/mapper/DefaultTemplatedConfigSetTest.java: public void init() throws IOException, InvalidSyntaxException, InterruptedException`


**Files changed:** 12

- `AGENTS.md`

- `CONTRIBUTING.md`

- `README.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/configuration-mapper/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`

- `src/main/bindings/SkipElementProperties.xjc`

- `.../OsgiTemplatedConfigurationSetHandler.java`

- `.../mapper/DefaultTemplatedConfigSetTest.java`


### java-embedded-compiler


**Files changed:** 22

- `AGENTS.md`

- `CONTRIBUTING.md`

- `README.md`

- `java-embedded-compiler-ecj/pom.xml`

- `.../compiler/ecj/EclipseCompilerUtilTest.java`

- `.../rest/northwind/services/CategoryInfo.java`

- `.../rest/northwind/services/CategoryInfo.java`

- `.../src/test/resources/jakarta.ws.rs-api-4.0.0.jar`

- `.../src/test/resources/javax.ws.rs-api-2.1.1.jar`

- `java-embedded-compiler-jdt/pom.xml`

- `.../api/filemanager/JdtCompilerUtilTest.java`

- `.../rest/northwind/services/CategoryInfo.java`

- `.../rest/northwind/services/CategoryInfo.java`

- `.../src/test/resources/jakarta.ws.rs-api-4.0.0.jar`

- `.../src/test/resources/javax.ws.rs-api-2.1.1.jar`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/integration-tests/spec.md`


### osgi-email


**Files changed:** 14

- `AGENTS.md`

- `README.md`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/integration-tests/spec.md`

- `.../specs/karaf-features/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `osgi-email-itest/pom.xml`

- `.../src/test/resources/test-features.xml`

- `osgi-email-karaf-features/pom.xml`

- `.../src/main/feature/feature.xml`

- `pom.xml`


### judo-meta-jql


**Files changed:** 8

- `AGENTS.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/osgi-itest/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `osgi-itest/src/test/resources/test-features.xml`

- `pom.xml`


### judo-meta-jsl


**Files changed:** 7

- `AGENTS.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `osgi-itest/src/test/resources/test-features.xml`

- `pom.xml`


### judo-zeta


**Files changed:** 12

- `AGENTS.md`

- `README.md`

- `docs/validation/architecture/overview.md`

- `docs/validation/reference/troubleshooting.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `.../java/hu/blackbelt/judo/zeta/itest/AGENTS.md`

- `osgi-itest/src/test/resources/AGENTS.md`

- `osgi-itest/src/test/resources/test-features.xml`

- `pom.xml`


### osgi-filestore

**API Surface:**

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: @Override`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: public String getCharacterEncoding()`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: @Override`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: public String getContentType()`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: @Override`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: public int getContentLength()`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: @Override`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: public long contentLength()`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: @Override`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: public InputStream getInputStream() throws IOException`

- `filestore-servlet/src/test/java/hu/blackbelt/osgi/filestore/servlet/MultipartLimitsTest.java: @Override`

- `filestore-servlet/src/test/java/hu/blackbelt/osgi/filestore/servlet/MultipartLimitsTest.java: public boolean isFinished()`

- `filestore-servlet/src/test/java/hu/blackbelt/osgi/filestore/servlet/MultipartLimitsTest.java: @Override`

- `filestore-servlet/src/test/java/hu/blackbelt/osgi/filestore/servlet/MultipartLimitsTest.java: public boolean isReady()`

- `filestore-servlet/src/test/java/hu/blackbelt/osgi/filestore/servlet/MultipartLimitsTest.java: @Override`

- `filestore-servlet/src/test/java/hu/blackbelt/osgi/filestore/servlet/MultipartLimitsTest.java: public void setReadListener(final ReadListener listener)`


**Files changed:** 25

- `AGENTS.md`

- `filestore-itest/pom.xml`

- `.../osgi/filestore/itest/FilestoreTest.java`

- `filestore-servlet/pom.xml`

- `.../hu/blackbelt/osgi/filestore/servlet/AGENTS.md`

- `.../filestore/servlet/AbstractUploadListener.java`

- `.../osgi/filestore/servlet/DownloadServlet.java`

- `.../filestore/servlet/JakartaUploadContext.java`

- `.../osgi/filestore/servlet/UploadAction.java`

- `.../osgi/filestore/servlet/UploadListener.java`

- `.../osgi/filestore/servlet/UploadServlet.java`

- `.../osgi/filestore/servlet/UploadUtils.java`

- `.../filestore/servlet/utils/CorsProcessor.java`

- `.../osgi/filestore/servlet/BlankTokenTest.java`

- `.../filestore/servlet/MultipartLimitsTest.java`

- `.../servlet/ServletConfigurationWarningTest.java`

- `.../osgi/filestore/servlet/WithoutOsgiTest.java`

- `.../filestore/servlet/utils/CorsProcessorTest.java`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`


### judo-meta-asm


**Files changed:** 10

- `.github/CIFLOW.md`

- `AGENTS.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `openspec/project.md`

- `osgi-itest/src/test/resources/AGENTS.md`

- `osgi-itest/src/test/resources/test-features.xml`

- `pom.xml`


### judo-meta-esm


**Files changed:** 10

- `AGENTS.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/esm-osgi-runtime/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `openspec/project.md`

- `osgi-itest/src/test/resources/AGENTS.md`

- `osgi-itest/src/test/resources/test-features.xml`

- `pom.xml`


### judo-meta-jcl


**Files changed:** 8

- `AGENTS.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/osgi-itest/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `osgi-itest/src/test/resources/test-features.xml`

- `pom.xml`


### judo-meta-keycloak


**Files changed:** 11

- `AGENTS.md`

- `README.md`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `openspec/project.md`

- `osgi-itest/src/test/resources/AGENTS.md`

- `osgi-itest/src/test/resources/test-features.xml`

- `pom.xml`


### judo-meta-liquibase


**Files changed:** 9

- `AGENTS.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `openspec/project.md`

- `osgi-itest/pom.xml`

- `osgi-itest/src/test/resources/test-features.xml`

- `pom.xml`


### judo-meta-measure


**Files changed:** 12

- `AGENTS.md`

- `model-test/src/test/resources/AGENTS.md`

- `model-test/src/test/resources/test-features.xml`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/measure-osgi/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `openspec/project.md`

- `osgi-itest/pom.xml`

- `osgi-itest/src/test/resources/test-features.xml`

- `pom.xml`


### judo-meta-psm


**Files changed:** 8

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `osgi-itest/pom.xml`

- `osgi-itest/src/test/resources/AGENTS.md`

- `osgi-itest/src/test/resources/test-features.xml`

- `pom.xml`


### judo-meta-query


**Files changed:** 11

- `AGENTS.md`

- `CONTRIBUTING.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/osgi-bundle/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `openspec/project.md`

- `osgi-itest/src/test/resources/AGENTS.md`

- `osgi-itest/src/test/resources/test-features.xml`

- `pom.xml`


### judo-meta-rdbms


**Files changed:** 8

- `AGENTS.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `openspec/project.md`

- `osgi-itest/src/test/resources/test-features.xml`

- `pom.xml`


### judo-meta-ui


**Files changed:** 11

- `AGENTS.md`

- `README.md`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/osgi-itest/spec.md`

- `.../specs/runtime/osgi-and-cli/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `osgi-itest/src/test/resources/test-features.xml`

- `pom.xml`


### judo-meta-expression

**API Surface:**

- `osgi-itest/src/test/java/hu/blackbelt/judo/meta/expression/osgi/itest/KarafFeatureProvider.java: public static final String KARAF_VERSION = "4.5.1"`


**Files changed:** 10

- `AGENTS.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../karaf45-jakarta-runtime/specs/osgi/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `.../osgi/itest/KarafFeatureProvider.java`

- `osgi-itest/src/test/resources/AGENTS.md`

- `osgi-itest/src/test/resources/test-features.xml`

- `pom.xml`


### judo-meta-expression-asm

**API Surface:**

- `osgi-itest/src/test/java/hu/blackbelt/judo/meta/expression/asm/osgi/itest/KarafFeatureProvider.java: public static final String KARAF_VERSION = "4.5.1"`


**Files changed:** 9

- `AGENTS.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `.../asm/osgi/itest/KarafFeatureProvider.java`

- `osgi-itest/src/test/resources/AGENTS.md`

- `osgi-itest/src/test/resources/test-features.xml`

- `pom.xml`


### judo-meta-expression-esm

**API Surface:**

- `osgi-itest/src/test/java/hu/blackbelt/judo/meta/expression/esm/osgi/itest/KarafFeatureProvider.java: public static final String KARAF_VERSION = "4.5.1"`


**Files changed:** 10

- `AGENTS.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/osgi-itest/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `openspec/project.md`

- `.../esm/osgi/itest/KarafFeatureProvider.java`

- `osgi-itest/src/test/resources/test-features.xml`

- `pom.xml`


### judo-meta-expression-psm

**API Surface:**

- `osgi-itest/src/test/java/hu/blackbelt/judo/meta/expression/psm/osgi/itest/KarafFeatureProvider.java: public static final String KARAF_VERSION = "4.5.1"`


**Files changed:** 12

- `AGENTS.md`

- `README.md`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/osgi-itest/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `openspec/project.md`

- `.../psm/osgi/itest/KarafFeatureProvider.java`

- `osgi-itest/src/test/resources/test-features.xml`

- `pom.xml`


### judo-psm-generator-jaxrs


**Files changed:** 19

- `AGENTS.md`

- `README.md`

- `.../main/resources/rest/api/rest.service.java.hbs`

- `.../rest/api/rest.service.operation.fragment.hbs`

- `.../rest/guice/guice-rest-provider.java.hbs`

- `.../rest/impl/application.config.impl.java.hbs`

- `.../resources/rest/impl/rest.service.impl.java.hbs`

- `.../main/resources/rest/impl/rest.utils.java.hbs`

- `.../rest/osgi/application.config.osgi.java.hbs`

- `judo-psm-generator-jaxrs-test/pom.xml`

- `.../generator/psm/jaxrs/test/CacheControlTest.java`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../karaf45-jakarta-runtime/specs/api/spec.md`

- `.../karaf45-jakarta-runtime/specs/guice/spec.md`

- `.../karaf45-jakarta-runtime/specs/osgi/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`


### judo-meta-script

**API Surface:**

- `osgi-itest/src/test/java/hu/blackbelt/judo/meta/script/osgi/itest/KarafFeatureProvider.java: public static final String KARAF_VERSION = "4.5.1"`


**Files changed:** 10

- `AGENTS.md`

- `README.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/osgi-itest/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `.../script/osgi/itest/KarafFeatureProvider.java`

- `osgi-itest/src/test/resources/test-features.xml`

- `pom.xml`


### judo-rdbms-schema


**Files changed:** 7

- `.../testupdateaction-backend/pom.xml`

- `.../judo/rdbms/schema/test/fixtures/AGENTS.md`

- `.../test/fixtures/RdbmsDatasourceFixture.java`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`


### judo-tatami-client


**Files changed:** 7

- `AGENTS.md`

- `.../pom.xml`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`


### judo-runtime-core

**API Surface:**

- `judo-runtime-core-guice-cxf/src/main/java/hu/blackbelt/judo/runtime/core/jaxrs/cxf/server/guice/providers/JacksonJaxbJsonProviderProvider.java: public class JacksonJaxbJsonProviderProvider implements Provider<JacksonXmlBindJsonProvider>`

- `judo-runtime-core-guice-cxf/src/main/java/hu/blackbelt/judo/runtime/core/jaxrs/cxf/server/guice/providers/JacksonJaxbJsonProviderProvider.java: public JacksonXmlBindJsonProvider get()`


**Files changed:** 59

- `AGENTS.md`

- `README.md`

- `judo-runtime-core-dao-rdbms-liquibase/pom.xml`

- `judo-runtime-core-guice-cxf/agent-docs/README.md`

- `judo-runtime-core-guice-cxf/pom.xml`

- `.../jaxrs/cxf/server/guice/providers/AGENTS.md`

- `.../guice/providers/CxfJaxrsServerProvider.java`

- `.../providers/JacksonJaxbJsonProviderProvider.java`

- `.../judo/runtime/core/guice/CalcApplication.java`

- `.../judo/runtime/core/guice/CalcModule.java`

- `.../judo/runtime/core/guice/CalcService.java`

- `.../core/guice/JudoCxfModuleProvidersTest.java`

- `judo-runtime-core-guice-filestore/pom.xml`

- `.../judo/runtime/core/filestore/guice/AGENTS.md`

- `.../core/filestore/guice/FileStoreServlets.java`

- `judo-runtime-core-guice-jetty/pom.xml`

- `.../runtime/core/jetty/guice/JettyContainer.java`

- `.../core/jetty/guice/JettyContainer.java.AGENTS.md`

- `.../jetty/guice/JettyContainerLifecycleTest.java`

- `judo-runtime-core-guice-keycloak/pom.xml`



## Module: judo-tatami

### Module Architecture (from AGENTS.md)

# judo-tatami — module agent doctrine

## Module purpose

`judo-tatami` is the **front and back ends** of the JUDO model-to-model
transformation chain plus the orchestrator that drives the whole chain. It owns
the two edges the pipeline cannot be assembled without: the *entry* edge, where a
designer-authored ESM (Editor Specific Model) is lowered into the canonical PSM,
and the *exit* edge, where an ASM is lowered into a Script model and that Script
model is compiled into an actually deployable OSGi bundle of operation classes.
Between those two edges sit the PSM→ASM→RDBMS/Keycloak/Expression/Measure steps,
which live in the sibling repository `judo-tatami-base` and are consumed here as
ordinary Maven dependencies.

Its second, equally load-bearing job is orchestration. `judo-tatami-workflow`
declares the *order* in which every step of the estate runs — steps from this
repo and from `judo-tatami-base` alike — sequencing them over a shared
`TransformationContext`, with parallel branches, conditional work, metrics and
per-step tracing. Three delivery shapes wrap that engine: an OSGi service for
Karaf, a Maven plugin for build-time generation, and a Karaf feature descriptor
that installs the entire pipeline into a container.

Position relative to its neighbours:

- **`judo-tatami-core`** (external dependency) is *below* this module: it
  supplies the primitives — `WorkFlowEngine`, `Work`, `WorkFlow`,
  `TransformationContext`, `AbstractTransformationWork` — that every step here
  extends. This repo contains no copy of them.
- **`judo-tatami-base`** (external dependency) is *beside* this module: it holds
  the middle transformation steps (PSM→ASM, PSM→Measure, ASM→RDBMS,
  ASM→Expression, ASM→Keycloak, RDBMS→Liquibase) that `judo-tatami-workflow`
  wires into its default workflows.
- **`judo-tatami-pipeline`** is *above* this module: it is the newer pipeline
  runner that consumes these transformation bundles. `judo-tatami-workflow` here
  is the workflow-engine generation of the same idea and remains the definition
  consumed by the Maven plugin and the Karaf features.

**Repository:** BlackBeltTechnology/judo-tatami ·
**Artifact:** `hu.blackbelt.judo.tatami:judo-tatami-parent` (aggregator POM,
version `1.1.0-SNAPSHOT`) ·
**License:** EPL-2.0 · **Java:** 21 ·
**Build:** Maven 3.9.4 with the bundled wrapper (`./mvnw`).

Core modules are **Epsilon-free** and run the Zeta engine (annotated Java rule
classes under `.../zeta/rules`) by default. The legacy Eclipse Epsilon **EOL/ETL
scripts** live only in `-etl` add-on modules (`judo-tatami-esm2psm-etl` holds
`src/main/epsilon/`); core reaches them through an `*EtlEngine` SPI resolved by
`EtlEngineRegistry` (ServiceLoader, or a DS component in Karaf). A missing
add-on fails fast with `EtlEngineMissingException` naming the artifact.
`judo-tatami-asm2script` and `judo-tatami-script2operation` run no ETL at all
(Java extractor / codegen).

## Reactor map

The root `pom.xml` declares its `<modules>` inside the `modules` profile, which
activates on `skipModules != true` — i.e. it is on by default, but a build that
does not name it explicitly still needs `-P modules` when the property is
otherwise set. Declared build order is the order below.

<modules>
  <module>judo-tatami-esm2psm</module>
  <module>judo-tatami-esm2psm-etl</module>
  <module>judo-tatami-asm2script</module>
  <module>judo-tatami-script2operation</module>
  <module>judo-tatami-esm-validation</module>
  <module>judo-tatami-esm-validation-etl</module>
  <module>judo-tatami-expression-esm-validation</module>
  <module>judo-tatami-expression-esm-validation-etl</module>
  <module>judo-tatami-workflow</module>
  <module>judo-tatami-workflow-osgi</module>
  <module>judo-tatami-workflow-maven-plugin</module>
  <module>judo-tatami-workflow-maven-plugin-docs</module>
  <module>judo-tatami-workflow-maven-plugin-test</module>
  <module>judo-tatami-karaf-features</module>
  <module>judo-tatami-osgi-itest</module>
</modules>

| Reactor module | Packaging | Reads → writes, and what it is for |
|---|---|---|
| `judo-tatami-esm2psm` | `bundle` | **ESM → PSM.** The pipeline's entry step: lowers the designer-facing editor model into the canonical platform model — namespaces, entity types, relations, transfer object types, actors, operations, measures, derived accessors and invariant constraints. Zeta-only core (`Esm2PsmZeta`, `zeta/rules/*Rules`); no Epsilon. Declares the `Esm2PsmEtlEngine` SPI for the ETL path. Emits `Esm2PsmTransformationTrace` mapping every source ESM `EObject` to its PSM counterpart. |
| `judo-tatami-esm2psm-etl` | `bundle` | **ETL add-on of ESM → PSM.** Holds `etl.Esm2Psm` (entry, still dual-mode), `Esm2PsmEtlEngineImpl`, the DS `Esm2PsmEtlEngineComponent`, the Epsilon scripts under `src/main/epsilon/`, and the ETL-vs-Zeta comparison tests. The only place Epsilon enters the ESM→PSM stage. |
| `judo-tatami-asm2script` | `bundle` | **ASM (+ Expression, JQL, Measure) → Script.** Extracts the JCL bodies embedded in an ASM — derived expressions, operation bodies — and materialises them as a typed Script model via the JCL script builders and the ASM/measure expression adapters. This is where declarative model content becomes executable program structure. |
| `judo-tatami-script2operation` | `bundle` | **Script → deployable operation bundle.** The pipeline's exit step, and the only one whose output is not a model: it generates Java operation sources from the Script model, compiles them in-process with the Java Embedded Compiler (JDT/ECJ backends), and packages the classes with TinyBundle into an OSGi bundle handed back as an `InputStream`. `pom.xml.template` under its resources is the POM stamped into that generated artifact. |
| `judo-tatami-esm-validation` | `bundle` | **ESM → diagnostics.** Structural validation of the editor model before any lowering happens, so a malformed ESM fails at the pipeline's front door rather than surfacing as an incomprehensible ASM defect later. `ValidationMode` (`EPSILON`/`ZETA`/`DUAL`) selects the engine; ZETA runs the real Java rules (`EsmValidator`). EVL goes through the `EsmValidationEtlEngine` SPI. The work item reports rather than transforms. |
| `judo-tatami-esm-validation-etl` | `bundle` | **ETL add-on of ESM validation.** `EsmValidationEtlEngineImpl` (EVL body) + DS component; Epsilon only here. |
| `judo-tatami-expression-esm-validation-etl` | `bundle` | **ETL add-on of expression-on-ESM validation.** `ExpressionValidationOnEsmEtlEngineImpl` (EVL body) + DS component; Epsilon only here. |
| `judo-tatami-expression-esm-validation` | `bundle` | **Expression (resolved over ESM) → diagnostics.** Validates the expression bodies written against an editor model. ZETA runs `ExpressionZetaValidator`; EVL goes through the `ExpressionValidationOnEsmEtlEngine` SPI. To do so it runs the real lowering chain — it depends on `esm2psm`, `psm2asm`, `psm2measure` and `asm2expression` — so an expression is checked against the ASM/measure context it will actually be evaluated in, not against a guess. |
| `judo-tatami-workflow` | `bundle` | **The orchestration definition — no model of its own.** Declares which steps run, in what order, and on which shared state: `AbstractTatamiPipelineWorkflow`, `DefaultWorkflow`, `EsmDefaultWorkflow` (starts at ESM), `PsmDefaultWorkflow` (starts at PSM), plus `CheckWork`, `WorkflowHelper`, `DefaultWorkflowSetupParameters`, `DefaultWorkflowSave` and the metrics collectors. Depends on every transformation and validation bundle in both this repo and `judo-tatami-base` — it is the single place the estate's step order is written down. |
| `judo-tatami-workflow-osgi` | `bundle` | **Runtime delivery of the workflow into Karaf.** Registers the workflow as an OSGi component, tracks incoming PSM model services (`PsmWorkflowDefaultPsmModelTracker`), and publishes each produced model back through `TransformationContextRegistrationService` so downstream bundles resolve them as services. Turns a batch pipeline into a container-resident, model-triggered process. |
| `judo-tatami-workflow-maven-plugin` | `maven-plugin` | **Build-time delivery of the same workflow.** Goals `esm-default-workflow`, `psm-default-workflow` and `default-workflow` run the pipeline during a consumer project's build; `DialectParam` selects the RDBMS dialects to generate for. This is how an application project gets generated artifacts without a running Karaf. |
| `judo-tatami-workflow-maven-plugin-docs` | `jar` | **Documentation artifact for the plugin.** Carries no Java: it renders the plugin's AsciiDoc (and the PlantUML diagrams produced by the `generate-github-asciidoc-diagrams` profile) into a publishable jar, so goal/parameter documentation is versioned and released alongside the plugin it describes. |
| `judo-tatami-workflow-maven-plugin-test` | `jar` | **End-to-end proof the plugin works.** Invokes the published goals against the Northwind demo ESM and PSM models and asserts the full artifact set (ASM, measure, RDBMS, Liquibase) comes out. Never installed as a library — it exists to fail the build when a mojo signature or workflow wiring regresses. |
| `judo-tatami-karaf-features` | `feature` | **Container installation descriptor.** `src/main/feature/feature.xml` declares 30+ Karaf features covering the metamodel OSGi bundles, the Epsilon/EMF/Xtext/CXF third-party stacks, and every tatami transformation bundle, so an operator installs the whole pipeline by feature name instead of resolving bundles by hand. Packaging-only — no sources. |
| `judo-tatami-osgi-itest` | `jar` | **Karaf Pax Exam proof of Zeta/ETL mode switch.** Test-only; install/deploy skipped. Boots Karaf 4.4.7 with feature `judo-tatami-psm2asm` (no Epsilon), then installs `judo-tatami-psm2asm-etl` late and flips the ConfigurationAdmin PID `hu.blackbelt.judo.tatami.transformation` ZETA↔ETL. See its `AGENTS.md`. |

## Build commands

Use the bundled Maven wrapper (`./mvnw`), never a repo-root `mvn`.

```sh
# Full build with all modules
./mvnw clean install -P modules

# Run all tests
./mvnw clean test -P modules

# Run a single module
./mvnw clean install -pl judo-tatami-workflow

# Run a single test class
./mvnw test -P modules -pl judo-tatami-esm2psm-etl -Dtest=Esm2PsmTypeTest

# Run a single test method
./mvnw test -P modules -pl judo-tatami-esm2psm-etl -Dtest=Esm2PsmTypeTest#testCreateType

# Skip tests
./mvnw clean install -P modules -DskipTests
```

> **Note:** The `-P modules` profile is required for all multi-module operations.
> Without it, only the parent POM is processed.

### Maven profiles

| Profile | Purpose |
|---------|---------|
| `modules` | Activates all submodule builds (required for most operations) |
| `generate-checksum` | Generates checksums for artifacts |
| `sign-artifacts` | GPG artifact signing (using simplify4u sign-maven-plugin) |
| `release-dummy` | Test release profile |
| `release-judong` | Deploy to JudoNG Nexus repository |
| `release-central` | Deploy to Maven Central (with Sonatype staging) |
| `generate-github-asciidoc-diagrams` | Generate PlantUML diagrams from AsciiDoc |
| `update-source-code-license` | Update license headers in source files |
| `performance` | Clears the Surefire `excludedGroups` exclusion so the performance-tagged comparison tests run |

## Configuration surface

The root `pom.xml` is the whole build contract: it holds every dependency
version, all plugin configuration, and the profiles above; submodule POMs
declare only their own dependencies. `install_tatami.karaf` is the Karaf shell
script that installs the released features into a container. Test logging is
shared — every module points at the repository-root `logback-test.xml` via
`${maven.multiModuleProjectDirectory}/logback-test.xml`, so a logging change is
made once, at the root, not per module. CI is defined by
`.github/workflows/build.yml` (build, test, deploy, release). The Karaf feature
descriptor is documented in its own directory `AGENTS.md`.

## Technology stack

### Core technologies

- **Eclipse Epsilon** (v2.8.0) — Legacy ETL engine; only in `-etl` add-on modules
- **Apache Karaf** (v4.4.7) — OSGi container for runtime deployment
- **Apache Felix** (`maven-bundle-plugin` v3.5.0) — OSGi bundle packaging
- **Google Guice** (v5.1.0) — Dependency injection
- **Google Guava** (v30.0-jre) — Core utilities
- **Java Embedded Compiler** (v1.1.0) — Runtime Java compilation (JDT and ECJ backends)
- **CXF** (v3.5.6) with **Jackson** (v2.17.2) — REST/JSON support
- **Lombok** (v1.18.48) — Boilerplate reduction

### Metamodel dependencies (`judo-meta-*`)

The metamodel libraries consumed by transformations: `judo-meta-esm` (Editor
Specific Model), `judo-meta-psm` (Platform Specific Model), `judo-meta-asm`
(Architecture Specific Model), `judo-meta-jql` (JUDO Query Language),
`judo-meta-expression` (expression model with ASM/ESM/PSM adapters),
`judo-meta-measure` (measurement model), `judo-meta-rdbms` (relational database
model), `judo-meta-liquibase` (database migration model), `judo-meta-keycloak`
(security/IAM model), `judo-meta-script` (script model) and `judo-meta-jcl`
(JUDO Code Language model).

### External transformation dependencies

- **judo-tatami-core** — Core transformation infrastructure (WorkFlowEngine, Work, WorkFlow, TransformationContext, AbstractTransformationWork)
- **judo-tatami-base** — Additional transformation steps not in this repo (PSM→ASM, ASM→RDBMS, ASM→Expression, ASM→Keycloak, PSM→Measure, RDBMS→Liquibase)
- **judo-tatami-util** — Shared transformation utilities

### Build & quality

- **Maven Surefire** (v3.5.1) — Test runner
- **JUnit 5 Jupiter** (v5.5.1) — Test framework
- **Mockito** (v5.25.0) — Mocking framework
- **Hamcrest** — Assertion matchers
- **JaCoCo** (v0.8.16) — Code coverage
- **SonarQube** (v3.9.1) — Static analysis (on `develop` branch)

## Development environment

**Required:**

- Java 21 JDK (Zulu distribution recommended)
- Maven 3.9.4+ (or use `./mvnw` wrapper)
- Access to JudoNG Nexus repository for dependency resolution

**Logback configuration:** All modules reference a shared `logback-test.xml` at
the repository root via `${maven.multiModuleProjectDirectory}/logback-test.xml`.

## Git workflow

- **Main Branch:** `develop`
- **Versioning:** `1.1.0-SNAPSHOT` (development versions use `major.minor.qualifier.date_commitId_branch` format)
- **Branch naming:** `feature/JNG-NUMBER_short_summary` for features, `bugfix/JNG-NUMBER_short_summary` for fixes
- **Every commit must reference a JIRA ticket** (e.g., `JNG-xxx`)
- **CI:** GitHub Actions on `judong` runner, JDK 21 Zulu, 30-minute timeout
- See [CIFLOW.md](.github/CIFLOW.md) for full CI/CD documentation

## Scope guard — invariants an edit must not break

1. The `-P modules` Maven profile must be active for any multi-module build or test execution.
2. Many transformation steps (PSM→ASM, ASM→RDBMS, etc.) live in the external `judo-tatami-base` dependency, not in this repository. This repo contains ESM→PSM (+ `-etl` add-ons), ASM→Script, Script→Operation, validations (+ `-etl` add-ons), and the workflow orchestration.
3. Epsilon EOL/ETL scripts live only in `-etl` add-on modules (`judo-tatami-esm2psm-etl/src/main/epsilon/`, packaged to `tatami/` in the JAR). Core modules never import `.etl` classes or Epsilon; the dependency points `-etl` → core. When modifying transformations, edit the `.eol`/`.etl` files, not generated Java code.
4. The `TransformationContext` is the central state-sharing mechanism — all Work items read input models from it and write output models back to it.
5. The `Script2Operation` module compiles generated Java code at runtime using the Java Embedded Compiler, producing an OSGi bundle as an `InputStream`.
6. RDBMS transformations support multiple database dialects (HSQLDB, PostgreSQL, Oracle) configured via `dialectList` in `DefaultWorkflowSetupParameters`.
7. Test models are loaded from external resources (`.model` files) — tests are integration-style, running actual transformations against test models.
8. Where a step ships both an Epsilon ETL and a Zeta Java rule set, the two are held to identical output by comparison tests. Changing one engine without the other breaks that equivalence, not just a test.

## Code instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

## Related documentation

- [README.md](README.md) — Project overview with Mermaid diagrams of the pipeline
- [CONTRIBUTING.md](CONTRIBUTING.md) — Development environment and contribution guidelines
- [CI/CD Flow](.github/CIFLOW.md) — Branching strategy and GitHub Actions workflows
- [judo-community](https://github.com/BlackBeltTechnology/judo-community) — Parent aggregator project

<!-- dox-doctrine -->
## Documentation Update Protocol (WRITE discipline)

Per-directory `AGENTS.md` files form a tree. Each directory `AGENTS.md` is the
per-file record for the files in that directory. This module-root `AGENTS.md`
holds doctrine + architecture pointers only — never a per-file index.

**Keep the root lean.** This file loads into every agent turn — every byte costs
tokens on every turn. A verbose root file buries the rules the model must follow
(signal dilution) and measurably degrades adherence; a lean file keeps doctrine
salient. Default assumption: your update does NOT belong in the root — route it
by the table below.

**Route every doc update by kind:**

| Kind of update | Goes in |
|---|---|
| New file in a directory, or its per-file detail / change history | Nearest directory `AGENTS.md`. Add a `` | `<basename>` | <purpose> | `` row, path-alphabetical. |
| Data flow, protocol, architecture rationale | `docs/architecture.md` or a `docs/<topic>.md` |
| End-user / developer setup | `README.md` |
| Cross-cutting rule every agent needs every turn (rare) | this module-root `AGENTS.md` |

**Read before editing (chain walk).** Before editing a file, read the nearest
`AGENTS.md` chain root→leaf so you know the file's recorded purpose, contracts,
and change history. Do not edit blind.

**Update after editing (closeout pass).** After changing a file, update its row
in the nearest directory `AGENTS.md`: find the file's row, update its purpose in
place; if absent, add it in path-alphabetical order. New directory → scaffold
its `AGENTS.md`. One row per file. The purpose carries a one-line summary, key
exported symbols, contracts/invariants, and `See change: <id>` history.

**Row style (caveman).** Short declarative fragments. Drop articles. Subject →
verb → object, present tense. One fact per row. Prefer concrete tokens (paths,
symbols, env vars) over prose. Keep identifiers verbatim.

**Size rule — split an over-large directory `AGENTS.md` file-based.** pi
auto-injects a directory `AGENTS.md` on every turn when cwd sits at/below it, so
an over-large directory `AGENTS.md` is not supported. Split it file-based: a row
exceeding the length threshold promotes to a per-file `<File>.AGENTS.md`
sidecar carrying that file's full detail (including every `See change:`). The
sidecar is pull-only — its name is not `AGENTS.md`, so pi never auto-injects it
— yet it stays search-indexed (`agents` doc_type). The directory `AGENTS.md`
keeps a one-line summary plus a `→ see `<File>.AGENTS.md`` pointer. Rows within
the threshold stay verbatim (lossless).

## Finding docs (READ discipline)

`kb_*` tools are faster and cheaper than raw search — they return a one-line
purpose + key exports per file, not raw bytes. **This fires on the ACTION, not
the intent** — before you `grep`/`rg` for a symbol, `cat`/read a file to learn
what it does, or chase an import, the kb call goes first. It fires **even
mid-task when you already know the file**; knowing the file does not exempt you.
When your reflex is the left column, run the right column instead:

| You're about to… | Do this FIRST instead |
|---|---|
| `grep -rn "SymbolName" src/` — find where a fn / type / const lives | `kb_search --doc-type agents "SymbolName"` — tree indexes key exports per file |
| `grep -rn "feature\|topic" src/` — how does X work / where's X handled | `kb_search "feature topic"` |
| `cat` / read a file just to learn its purpose before editing | `kb agents <path>` — one-line purpose + exports + change history |
| chase imports / callers across files | `kb_neighbors <path\|heading>` |
| read one doc section in full | `kb_get <path> <section>` |

**Fall-through (explicit):** if the kb call returns nothing relevant, `rg` /
source read is allowed — then add the missing directory `AGENTS.md` row per the
WRITE discipline. kb does NOT replace grep; it goes first.


## Design

## Context

The largest and riskiest step of the Java 25 work. It is done on Java 21, so that it can be released and used on its own.

## Goals / Non-Goals

**Goals:** the same application behaviour on Karaf 4.5, proven by the same tests.
**Non-Goals:** supporting `javax` and `jakarta` applications in one container.

## Decisions

**D1 One coordinated branch.** All modules move on one feature branch in rank order. Merging half of it would leave `develop` without a working platform. Pull requests merge upstream first, in one session.

**D2 Mechanical conversion first.** One commit per module contains only the scripted package change. Manual fixes follow in separate commits, so that reviewers can skip the first one. The script is `convert-jakarta.py`. Run on all 39 modules on 2026-12-30 it left two places for a manual change, and a second run changed nothing. It also removes the CXF features from `test-features.xml`: the tests of the model modules install them without need, and do not start on Karaf 4.5 with them.

**D3 Convert three APIs only.** `javax.ws.rs`, `javax.servlet` and `javax.xml.bind` become `jakarta`. The trial ran with everything else on `javax`: `annotation`, `inject`, `mail`, `json`, `validation`, `transaction`. OSGi `Import-Package` ranges, SCR descriptors, `feature.xml` files, templates (`*.hbs`) and string literals are converted too.

**D4 Old JAXB for libraries.** A library that needs `javax.xml.bind` gets it from the ServiceMix bundles, as in the trial. docx4j is the known open case (finding F13).

**D5 No maintenance of the old line.** Decided by Robert Csakany on 2026-12-30: no support for the old Karaf, so there are no maintenance branches. Published `javax` releases stay available, but get no fixes. Because of that, `develop` must stay releasable until all pull requests are ready: they are merged together, and the last release before the merge is named in the migration guide. The 16 modules whose published result changes get the next major version. The 20 script-only modules, `judo-meta-jsl`, `java-embedded-compiler` and `judo-tatami-client` change only their tests and keep their version, because a new major version of a model would force everything that uses it to be rebuilt.

**D6 JNG-6488 step 3 comes first.** Guice 6 and Guava 33 change the same Karaf features. JNG-6488 is done.

**D7 One variant.** Only the Jakarta variant is published, no `javax` twin per release. `guice-cxf` and `guice-jetty` move to CXF 4 and Jetty 12 together with the rest, coordinated with `standalone-guice-runtime`, which is developed at the same time.

**D9 What the script alone is enough for.** Tried on JDK 21 with the published versions of the other modules: 20 modules build and pass their tests after the script. In 17 of them the log confirms Karaf 4.5.1. `judo-meta-query` and `mapper` pass, but keep no Karaf log. `judo-rdbms-schema` has no test in Karaf. `osgi-email`, `judo-tatami` and `judo-meta-jsl` need more, see their module tasks.

**D10 CXF features belong to `karaf-features`.** All other feature files for third-party libraries are there. The repository is `mvn:hu.blackbelt.karaf.features/apache-cxf-features/${karaf-features-version}/xml/features`; it replaces `mvn:org.apache.cxf.karaf/apache-cxf/...` and needs `jackson-features` next to it. The feature names stay the same, but only the ones JUDO uses exist.

**D11 Branch versions.** The local build uses the snapshots of the other modules, but CI uses the versions in `pom.xml`. After each group of ranks, the `<name>-version` properties of the next modules are set to the versions published from this branch (`..._feature_JNG_6548_Karaf45Jakarta`). Otherwise their CI runs with the old `develop` versions and fails. The release after the merge replaces them.

**D8 Known start problem.** Starts of Northwind sometimes stall, also on Karaf 4.4 (JNG-6526). A stalled start is repeated and counted, not treated as a failure of this change.

## Risks / Trade-offs

- Spring stays on 5.3, which gets no free updates any more. Spring 6 needs Jakarta transactions, but Pax TransX is still `javax`.
- PostgreSQL, the reference projects, frontends and performance were not part of the trial.
- Missing `Import-Package` changes only show at runtime. Integration tests must start every feature, not only compile.
- 39 modules on one branch drift from `develop`. The branch should be short-lived.

## Batch run

JDK 21. Expect stops: this change is not mechanical everywhere.

