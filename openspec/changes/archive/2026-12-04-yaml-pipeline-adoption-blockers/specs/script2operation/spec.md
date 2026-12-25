## ADDED Requirements
### Requirement: One Java implementation, run once in every mode
`Script2OperationWork` SHALL call the Java implementation (`Script2Operation.executeScript2OperationGeneration`)
exactly once in `ETL`, `ZETA` and `DUAL` mode, SHALL log it at INFO as the Java implementation, and SHALL NOT log a
fallback or a Zeta comparison. `DUAL` mode SHALL log at DEBUG that the stage has one implementation.

#### Scenario: Default ZETA mode
- **GIVEN** the script model of a Northwind ASM in the context
- **WHEN** `Script2OperationWork` runs in its default mode
- **THEN** the operation bundle stream is stored in the context
- **AND** the INFO line "Executing Script to Operation (Java implementation)" is logged once
- **AND** no WARN line containing "falling back" is logged

#### Scenario: DUAL mode
- **WHEN** `Script2OperationWork` runs in `DUAL` mode
- **THEN** the Java implementation runs once
- **AND** no Zeta comparison WARN is logged
