## ADDED Requirements

### Requirement: Features resolve on Karaf 4.5 without CXF

Every feature in `feature.xml` SHALL resolve on Apache Karaf 4.5. No feature SHALL depend on a CXF feature, because no
installed bundle imports a CXF or JAX-RS package. A container that needs CXF SHALL install the CXF features itself.

#### Scenario: Features are verified without a CXF repository
- **GIVEN** the feature repositories of Karaf 4.5.1, with no CXF feature repository
- **WHEN** the `verify` goal of `karaf-maven-plugin` runs on the feature descriptor
- **THEN** every feature resolves

#### Scenario: Transformation runs on Karaf 4.5
- **GIVEN** a Karaf 4.5.1 container with the feature repository registered
- **WHEN** the `judo-tatami-psm2asm` feature is installed and a PSM model is transformed
- **THEN** the transformation produces a non-empty ASM model
