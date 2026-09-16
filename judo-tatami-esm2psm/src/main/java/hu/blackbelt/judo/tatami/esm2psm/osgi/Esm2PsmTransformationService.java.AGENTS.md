# `Esm2PsmTransformationService.java`

`@Component(service = Esm2PsmTransformationService.class)` running the ETL transformation inside the container. `install(EsmModel)` builds an empty `PsmModel`, resolves the script from bundle entry `/tatami/esm2psm/transformations/psm/esmToPsm.etl`, and registers the produced `Esm2PsmTransformationTrace` as a `TransformationTrace` service.
Failure rethrows after dumping the `StringBuilderLogger` buffer in red.