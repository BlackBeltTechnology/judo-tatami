## ADDED Requirements
### Requirement: One Java implementation, run once in every mode
`Asm2ScriptWork` SHALL call the Java implementation (`Asm2Script.executeAsm2Script`) exactly once in `ETL`, `ZETA`
and `DUAL` mode, SHALL log it at INFO as the Java implementation, and SHALL NOT log a fallback. Exceptions from the
implementation SHALL propagate. `DUAL` mode SHALL log at DEBUG that the stage has one implementation.

#### Scenario: Default ZETA mode
- **GIVEN** an ASM and a measure model in the context
- **WHEN** `Asm2ScriptWork` runs in its default mode
- **THEN** the script model is populated
- **AND** the INFO line "Executing ASM to Script (Java implementation)" is logged once
- **AND** no WARN or ERROR line containing "falling back" is logged

#### Scenario: ETL and DUAL mode
- **WHEN** `Asm2ScriptWork` runs in `ETL` and in `DUAL` mode on the same models
- **THEN** both script models have the same content count as the ZETA one
- **AND** no Zeta comparison WARN is logged
