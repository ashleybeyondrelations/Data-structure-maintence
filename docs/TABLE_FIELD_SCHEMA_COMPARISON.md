# BDK table/field editor and schema/Java comparison

Update: this report is the pre-change audit. The grouped editors, inference flags, native-table declaration and local interface builder described in [Development](DEVELOPMENT.md#implemented-baseline-and-acceptance-evidence) and [User guide](USER_GUIDE.md#add-a-database-field-through-the-interface) have since been implemented. The inventories below remain dated evidence rather than current control counts.


This is a read-only review of the current app metadata for AZ1001 (Table) and AZ1002 (Field), all 37 configured containers (including MASTER/CREATE/administration/Java variants and utility forms), Java's generated edit screens, all available Java source files, and the schema compiler. No application data, screen layouts or Java sources were changed.

The two applications may use different rules. The compatibility test is whether one can infer the other system's required metadata safely, preserve explicit overrides, and identify ambiguous mappings. Matching every implementation rule is unnecessary.

## Findings

| Current metadata | Table AZ1001 | Field AZ1002 |
|---|---:|---:|
| Native dictionary columns | 87 | 78 |
| Distinct enabled, visible inputs in MASTER | 13 | 19 |
| Properties with detected Java consumers outside their own editors/beans | 13 | 29 |
| Properties referenced directly by DbFixFields | 4 | 10 |
| Java-consumed properties without an enabled visible MASTER input | 5 | 12 |

These are static exposure counts, not a usability test or proof that a conditional control is editable for every record. Existing-record key protection still applies. The Field MASTER also contains a twentieth distinct property as a noneditable control. CREATE/ADMINS/W00001 and utility forms expose additional properties; a missing MASTER control does not necessarily mean there is no editor anywhere.

The most relevant missing advanced override control is **AZ1002 A016 `sQLDataType`**: the app reads it, and Java's separate `GEN_SQL_COL` utility reads it, but it has no input in the ordinary BDK Field MASTER/CREATE/administration editors. The separate **Guide field maintenance** screen (`AZ1002GUIDE1`) does expose it. **A012 `defaultValue`** is used by DbFixFields but is absent from MASTER (available in ADMINS/W00001). Neither difference requires an extra manual value when a compatible default can be inferred. The app's physical SQL default is held separately in `sql_dictionary_fields`, so adding a default-value control alone would not synchronize SQL defaults.

## Shared schema inputs and inference

| Property | BDK editor exposure | Java DbFixFields | Current app | Compatible inference / decision |
|---|---|---|---|---|
| Table C000/C001; field C000/C001/C002 | MASTER | Identifies metadata records | Identifies metadata records | Shared identifiers; full-key mirrors A000 need no extra manual input. |
| Table A003 `sqlName` | MASTER; readonly in several other variants | Uses Java `ap` table prefix | Uses saved native SQL name directly | Prefix handling can remain emitter-specific; do not rewrite the shared name to include `ap`. |
| Field A003 `sqlName` | MASTER/CREATE/administration | SQL column name | SQL column name | Shared directly; new-name generation already supplies a default. |
| Field A002 `fieldTypeId` | MASTER | Reads AZ1028 → AZ1021 to choose SQL type; CT forces TEXT | Explicit A016 takes precedence, otherwise the type catalogs supply a fallback; CT/non-TEXT conflicts currently block the new action | Forward inference from semantic field type to SQL type is reasonable. Reverse inference is ambiguous: VARCHAR does not distinguish upper/lower case, passwords, descriptions or other semantic field types. Preserve the chosen field type. |
| Field A016 `sQLDataType` | GUIDE1 only; absent from ordinary BDK editors | Not read by DbFixFields's type selection; used by Java GEN_SQL_COL | Direct SQL type override | Expose as an advanced override; show the inferred effective type and its source. Different precedence rules are acceptable if the override can be represented for both paths. |
| Field N002 `maximumLength` | MASTER | Character width; decimal precision = length + 1 | Same width/decimal convention | Already shared; do not add another independent size value. |
| Field N005 `dataPrecision` | MASTER | Decimal scale, dialect-specific double sizing | Decimal scale and timestamp precision | Share where semantics agree; retain dialect-specific handling where needed. |
| Field N004 `fieldLength` | CREATE/administration, not MASTER | Initial key-column VARCHAR width in createTable | Legacy record-codec key slice length; ordinary SQL width comes from N002 | A simple character key can default fieldLength from maximumLength (or vice versa) when unambiguous. Do not apply this blindly to numeric/native surrogate keys or an existing compound legacy key. |
| Field N003 `beginSubstring` | CREATE/administration, not MASTER | No direct DbFixFields use detected | Legacy record-codec key slice start | Derive sequential starts only from a verified key order and lengths; preserve explicit legacy positions. |
| Table N027 / Field N014 `isJava` | MASTER | Gates table/field participation (notes have a special exception) | Does not gate native persistent storage | Keep this as Java participation metadata. The app can store every persistent table while Java handles only marked tables; no need to copy Java's filter. |
| Field A012 `defaultValue` | Administration, not MASTER | Constructs typed SQL defaults | UI/backend default expression; physical SQL default is separate metadata | A typed literal may supply an inferred SQL default; a SQL literal may supply a field default when valid for the field. Calls, UI expressions and dialect-specific SQL expressions require explicit handling; never copy them as SQL literals automatically. This bidirectional inference is a proposal, not currently installed. |
| Table/field descriptions | MASTER | Not direct DDL inputs | Declaration title/control label; no DDL effect | Keep editable as shared authoring metadata; name inference is a convenience, not an ongoing forced rename. |

DbFixFields evidence: table eligibility at lines 89–92; field eligibility/type/CT/width selection at 512–553; default construction at 650–762; initial key creation at 835–851. The app's corresponding logic is `erp/dictionary_schema.py` (`sql_type`, `definition`, `plan`) and `erp/schema_maintenance.py`. Java's older `GEN_SQL_COL.java:65–87` is a separate explicit-SQL-type path, not the same algorithm as DbFixFields.

## SQL attributes beyond the two ordinary BDK editors

The app also reads normalized SQL attributes: nullability, SQL default kind/value, unsigned, extra/auto-increment, character set/collation, engine, ordered primary/index/foreign keys and checks. These live in `sql_dictionary_*` tables and are not ordinary AZ1001/AZ1002 inputs on the surveyed editors. Legacy AZ1002 A020–A023 key segments describe related-key/lookup binding; they should not be treated as a replacement for a table's ordered SQL primary-key declaration.

Some SQL attributes can have inferred defaults: ordinary optional fields can begin nullable; new tables can inherit engine/charset/collation; a simple declared C-key can supply a key length; compatible literal defaults can be translated. Existing data, explicit overrides, key identity and SQL constraints must win over inference. This suggests showing **effective value + source (explicit/inferred/inherited)** rather than making users fill in every SQL detail. It does not require identical Java and app rules.

The current Update schema call applies safe missing columns and non-key type-only widening, and reports narrowing, renames, constraint/key changes and required backfills. That execution policy may remain more conservative than DbFixFields while using equivalent metadata.

## Java-used properties absent from MASTER

These are not recommendations to expose internal state such as counters as ordinary inputs. They identify authoring choices that need a home or an explained inference.

### Table

| ID | Property | Other surveyed editable screens | Java evidence |
|---|---|---|---|
| AZ1001A017 | `lastKey` | — | [rise/handcode/getKey.java:251](/home/devuser/beyondrelations-workflo/src/main/java/rise/handcode/getKey.java:251) |
| AZ1001A030 | `installationTypeId` | ADMINS, W00001 | [rise/jndi/InsertsNewMetadata.java:680](/home/devuser/beyondrelations-workflo/src/main/java/rise/jndi/InsertsNewMetadata.java:680) |
| AZ1001N042 | `isEnableChangeLog` | — | [rise/jndi/SavesRecordChanges.java:367](/home/devuser/beyondrelations-workflo/src/main/java/rise/jndi/SavesRecordChanges.java:367) |
| AZ1001N052 | `keySegments` | JAVAED, ADMINS, W00001 | [rise/Global.java:1710](/home/devuser/beyondrelations-workflo/src/main/java/rise/Global.java:1710) |
| AZ1001N057 | `isHidden` | — | [rise/jndi/InsertsNewMetadata.java:681](/home/devuser/beyondrelations-workflo/src/main/java/rise/jndi/InsertsNewMetadata.java:681) |

### Field

| ID | Property | Other surveyed editable screens | Java evidence |
|---|---|---|---|
| AZ1002A007 | `outputMask` | CREATE, ADMINS, W00001 | [rise/browserAll.java:2434](/home/devuser/beyondrelations-workflo/src/main/java/rise/browserAll.java:2434) |
| AZ1002A012 | `defaultValue` | ADMINS, W00001 | [rise/jndi/DbFixFields.java:663](/home/devuser/beyondrelations-workflo/src/main/java/rise/jndi/DbFixFields.java:663) |
| AZ1002A016 | `sQLDataType` | GUIDE1 | [rise/jndi/GEN_SQL_COL.java:73](/home/devuser/beyondrelations-workflo/src/main/java/rise/jndi/GEN_SQL_COL.java:73) |
| AZ1002A029 | `controlTypeId` | CREATE, ADMINS, W00001 | [rise/handcode/view/mf/WorkOrderStops.java:168](/home/devuser/beyondrelations-workflo/src/main/java/rise/handcode/view/mf/WorkOrderStops.java:168) |
| AZ1002A035 | `javaFormatMask` | — | [rise/Global.java:1520](/home/devuser/beyondrelations-workflo/src/main/java/rise/Global.java:1520) |
| AZ1002A037 | `workfloLabel` | CREATE, ADMINS, W00001, FORMAT | [rise/jndi/SavesRecordChanges.java:384](/home/devuser/beyondrelations-workflo/src/main/java/rise/jndi/SavesRecordChanges.java:384) |
| AZ1002A048 | `hoverText` | ADMINS, W00001 | [rise/browserAll.java:2082](/home/devuser/beyondrelations-workflo/src/main/java/rise/browserAll.java:2082) |
| AZ1002A053 | `backroundDefaultColor` | FORMAT | [rise/browserAll.java:4333](/home/devuser/beyondrelations-workflo/src/main/java/rise/browserAll.java:4333) |
| AZ1002A054 | `foregroundDefaultColor` | FORMAT | [rise/browserAll.java:4334](/home/devuser/beyondrelations-workflo/src/main/java/rise/browserAll.java:4334) |
| AZ1002N004 | `fieldLength` | CREATE, ADMINS, W00001 | [rise/jndi/DbFixFields.java:844](/home/devuser/beyondrelations-workflo/src/main/java/rise/jndi/DbFixFields.java:844) |
| AZ1002N012 | `isLogChanges` | — | [rise/jndi/SavesRecordChanges.java:333](/home/devuser/beyondrelations-workflo/src/main/java/rise/jndi/SavesRecordChanges.java:333) |
| AZ1002N017 | `isRemoveField` | CREATE, ADMINS, W00001 | [rise/services/ConvertBdkNames.java:516](/home/devuser/beyondrelations-workflo/src/main/java/rise/services/ConvertBdkNames.java:516) |

Table change-log enablement (N042) and field change-log selection (N012) work together in `SavesRecordChanges`. Table key count N052 is used by security logic and can potentially be derived from the correct logical key declaration. Table A017 `lastKey` is operational state, not a normal schema setting. Field formatting, control type, hover text and colors are Java presentation settings; they are unrelated to SQL DDL but remain valid editor requirements for shared Java generation/runtime data.

## Properties consumed during Java generation

Some properties affect emitted Java even without a later runtime metadata read:

| Property | Current exposure | Generator behavior |
|---|---|---|
| AZ1001 A019 `maskSeparationCharacter` | ADMINS/W00001, absent from MASTER | AZJAVA51 BASIC 0145 uses it when preparing key separation. |
| AZ1002 A034 `fieldGroup` | Readonly in MASTER; editable in CREATE/ADMINS/W00001 | AZJAVA46 BASIC 6665–6685 builds a radio group name from it. |
| AZ1002 A047 `schemaNote` | ADMINS/W00001, absent from MASTER | AZBEANB2 BASIC 2140–2160 interprets the exact sentinel **BEY 3104** to emit `ValidatesChangedValue.compareAndComplainWhenChanged` in a setter. Despite its name, this can change generated behavior. |

These belong in the shared metadata review too. Missing runtime getter evidence alone would have overlooked their generator use.

## Screen variants

Unique properties are counted once per container. “Enabled/visible” describes stored control configuration, before record-specific security/conditions and existing-record key restrictions.

| Container | Title | Distinct own-table controls | Enabled/visible properties |
|---|---|---:|---:|
| AZ1001MASTER | Table | 13 | 13 |
| AZ1001JAVAED | Java SQL Relevent Edit | 20 | 18 |
| AZ1001CREATE | Create Table | 17 | 15 |
| AZ1001ADMINS | EDIT Table | 35 | 32 |
| AZ1001W00001 | Edit Table | 35 | 32 |
| AZ1001BADKEY | Bad Key Scan | 9 | 0 |
| AZ1001C1001Y | Copy (Restore) Table MetaData from ARC | 2 | 0 |
| AZ1001CONVRT | Data Conversion | 10 | 1 |
| AZ1001COPYAT | Table | 2 | 0 |
| AZ1001COPYIT | Clone Table | 2 | 2 |
| AZ1001COPYOP | Table to Clone | 0 | 0 |
| AZ1001DELETE | Remove Table | 2 | 0 |
| AZ1001EXPORT | Export Table Data | 4 | 0 |
| AZ1001FORM03 | Create Query | 3 | 3 |
| AZ1001FORM04 | Create JSON | 3 | 3 |
| AZ1001FORMAT | Format Table Meta Data | 12 | 9 |
| AZ1001PACKIT | Pack Table and Layouts | 2 | 2 |
| AZ1001PACKOP | Package Propeties | 0 | 0 |
| AZ1001RESIZE | Reconfigure Table and DataFile | 8 | 7 |
| AZ1001RESTOR | Restore Table from ARC | 2 | 0 |
| AZ1001RISEIT | Search Rise for Table | 2 | 0 |
| AZ1001SEGMEN | View Key Segments | 9 | 0 |
| AZ1001UPDATE | Global Update | 6 | 4 |
| AZ1001WIZARD | Table Wizard | 6 | 0 |
| AZ1002MASTER | Field | 20 | 19 |
| AZ1002CREATE | Create a Field | 39 | 39 |
| AZ1002ADMINS | EDIT Field | 47 | 46 |
| AZ1002W00001 | Edit Field | 47 | 46 |
| AZ1002CLEARF | ClearField | 5 | 5 |
| AZ1002FGREP1 | sql Name Search | 3 | 0 |
| AZ1002FGREP2 | Alternate Search | 3 | 0 |
| AZ1002FGREP3 | Alternate Search | 3 | 0 |
| AZ1002FGREPJ | Search Java Source | 3 | 0 |
| AZ1002FGREPS | Search for a Field | 3 | 0 |
| AZ1002FORMAT | Field Format | 24 | 18 |
| AZ1002GUIDE1 | Guide field maintenance | 8 | 8 |
| AZ1002UPDATE | Update a Field | 4 | 0 |

## Complete property matrix

MASTER = an enabled visible input exists in the current app's compiled metadata. “Other inputs” excludes MASTER. Java edit = the property appears as a named control in generated Java MASTER/JAVAED source (presence only, not editability). Java consumer = a member/constant reference outside the two beans and their own edit/browser/lookup screens. DbFixFields = a direct reference anywhere in that class, including diagnostics/key creation, not necessarily every update branch. Generator = a detected static BDK reference. A dash means no reference was detected by this scan; **it does not establish that a field is unused**.

### AZ1001

| Code | SQL property | MASTER | Other inputs | App schema role | DbFixFields | Java consumer | Java edit | BDK generator |
|---|---|---|---|---|---|---|---|---|
| A000 | `tableKey` | — | — | identity | — | — | — | Yes |
| A001 | `tableDesc` | Yes | CREATE | declaration title (not DDL) | — | Yes | MASTER | Yes |
| A002 | `odbcName` | — | — | — | — | — | — | — |
| A003 | `sqlName` | Yes | — | DDL table name | Yes | Yes | MASTER | Yes |
| A004 | `noteTitle` | — | — | — | — | — | — | — |
| A005 | `deleteRoutine` | — | — | — | — | — | — | — |
| A006 | `copyRoutine` | — | — | — | — | — | — | — |
| A007 | `readRoutine` | — | — | — | — | — | — | — |
| A008 | `nativeTableDefinition` | — | — | — | — | — | — | — |
| A009 | `attachmentsFolderStructure` | Yes | JAVAED, ADMINS, W00001 | — | — | Yes | MASTER | — |
| A010 | `traceTableId` | — | — | — | — | — | — | — |
| A011 | `fileDirectoryId` | — | CREATE, ADMINS, W00001 | — | — | — | — | — |
| A012 | `fileDirectory` | — | — | — | — | — | — | — |
| A013 | `extractRoutine` | — | — | — | — | — | — | — |
| A014 | `writeRoutine` | — | — | — | — | — | — | — |
| A015 | `conversionRoutine` | — | CONVRT | — | — | — | — | — |
| A016 | `keyMask` | — | ADMINS, W00001 | — | — | — | — | — |
| A017 | `lastKey` | — | — | — | — | Yes | — | — |
| A018 | `screenFormLabel` | — | JAVAED, ADMINS, W00001, FORMAT, UPDATE | — | — | — | — | — |
| A019 | `maskSeparationCharacter` | — | ADMINS, W00001 | — | — | — | — | Yes |
| A020 | `sqlConversionOrder` | — | — | — | — | — | — | — |
| A021 | `fieldTypeId` | — | — | — | — | — | — | — |
| A022 | `logField` | — | — | — | — | — | — | — |
| A023 | `qualifiedName` | — | — | — | — | — | — | — |
| A024 | `fileTypeId` | — | CREATE, ADMINS, W00001 | — | — | — | — | — |
| A025 | `browserLabel` | — | JAVAED, ADMINS, W00001, FORMAT, UPDATE | — | — | — | — | — |
| A026 | `reportLabel` | — | FORMAT | — | — | — | — | — |
| A027 | `mergeRoutine` | — | — | — | — | — | — | — |
| A028 | `deleteRoutine2` | — | — | — | — | — | — | — |
| A029 | `renameRoutine` | — | — | — | — | — | — | — |
| A030 | `installationTypeId` | — | ADMINS, W00001 | — | — | Yes | — | — |
| A031 | `cloneLaunchFrame` | — | JAVAED, ADMINS, W00001 | — | — | — | — | — |
| A032 | `controlTypeId` | Yes | JAVAED, CREATE, ADMINS, W00001, FORMAT | — | — | — | MASTER | — |
| A033 | `formatTagsId` | — | JAVAED, ADMINS, W00001, FORMAT | — | — | — | — | — |
| A034 | `workfloLabel` | — | JAVAED, ADMINS, W00001, FORMAT, UPDATE | — | — | — | — | — |
| A035 | `hoverText` | — | JAVAED, ADMINS, W00001 | — | — | — | — | — |
| A036 | `sqlQueryAlias` | — | FORM03, FORM04 | — | — | — | — | — |
| A037 | `masterFileIdSortKey` | — | — | — | — | — | — | — |
| A038 | `siteId` | — | — | — | — | — | — | — |
| A039 | `legacy_A039` | — | — | — | — | — | — | — |
| A040 | `revisedBy` | — | — | — | — | — | — | — |
| C000 | `moduleId` | Yes | JAVAED, CREATE, ADMINS, W00001, COPYIT, FORM03, FORM04, PACKIT, RESIZE | identity | Yes | Yes | MASTER | — |
| C001 | `tableId` | Yes | JAVAED, CREATE, ADMINS, W00001, COPYIT, FORM03, FORM04, PACKIT, RESIZE | identity | Yes | Yes | MASTER | — |
| N000 | `strings` | — | CREATE, ADMINS, W00001, RESIZE | — | — | — | — | — |
| N001 | `numerics` | — | CREATE, ADMINS, W00001, RESIZE | — | — | — | — | — |
| N002 | `keyLength` | Yes | JAVAED, CREATE, ADMINS, W00001, RESIZE | — | — | — | MASTER | — |
| N003 | `recordSize` | — | CREATE, ADMINS, W00001, RESIZE | — | — | — | — | — |
| N006 | `relatedKeyFontSize` | — | JAVAED, ADMINS, W00001, FORMAT | — | — | — | — | — |
| N007 | `relatedKeyCellWidth` | — | JAVAED, ADMINS, W00001, FORMAT | — | — | — | — | — |
| N009 | `isPerfectWorkInstructionsTable` | — | — | — | — | — | — | — |
| N010 | `isBuildMerger` | — | — | — | — | — | — | — |
| N011 | `pseudoFields` | — | — | — | — | — | — | — |
| N012 | `isJavaErp` | — | — | — | — | — | — | — |
| N013 | `fileChecked` | — | — | — | — | — | — | — |
| N014 | `isUpdateForTable` | — | JAVAED, ADMINS, W00001, FORMAT, UPDATE | — | — | — | — | — |
| N022 | `dataVerified` | — | — | — | — | — | — | — |
| N026 | `records` | — | — | — | — | — | — | — |
| N027 | `isJava` | Yes | JAVAED, CREATE, ADMINS, W00001 | — | Yes | Yes | MASTER | Yes |
| N028 | `isSqlOk` | Yes | — | — | — | — | MASTER | — |
| N035 | `isDefaultChangeLogTrueForFields` | — | — | — | — | — | — | — |
| N036 | `isDisableTrace` | Yes | — | — | — | Yes | MASTER | — |
| N037 | `isDelete` | Yes | ADMINS, W00001 | — | — | — | MASTER | — |
| N038 | `sequenceBegin` | Yes | JAVAED, CREATE, ADMINS, W00001 | — | — | — | MASTER | — |
| N039 | `sequenceInterval` | Yes | JAVAED, CREATE, ADMINS, W00001 | — | — | Yes | MASTER | — |
| N040 | `isSharedFile` | — | CREATE, ADMINS, W00001, RESIZE | — | — | — | — | — |
| N041 | `isEnableIndexes` | — | CREATE, ADMINS, W00001 | — | — | — | — | — |
| N042 | `isEnableChangeLog` | — | — | — | — | Yes | — | — |
| N043 | `isEnableNotes` | — | ADMINS, W00001 | — | — | — | — | — |
| N044 | `isJavaOe` | — | — | — | — | — | — | — |
| N045 | `isCopyRelatedRecords` | — | ADMINS, W00001 | — | — | — | — | — |
| N046 | `isAskBeforeCopy` | — | ADMINS, W00001 | — | — | — | — | — |
| N047 | `isEnableEditFromLookup` | — | — | — | — | — | — | — |
| N048 | `isEnableRecordCombine` | — | — | — | — | — | — | — |
| N049 | `isError` | — | — | — | — | — | — | — |
| N050 | `isDistribute` | — | — | — | — | — | — | — |
| N051 | `isEnableCreateVector` | — | — | — | — | — | — | — |
| N052 | `keySegments` | — | JAVAED, ADMINS, W00001 | — | — | Yes | — | — |
| N053 | `isEnableAddFromLookup` | — | — | — | — | — | — | — |
| N054 | `isEnableTextDump` | — | — | — | — | — | — | — |
| N055 | `isBuildRename` | — | — | — | — | — | — | — |
| N056 | `isNewTable` | — | — | — | — | — | — | — |
| N057 | `isHidden` | — | — | — | — | Yes | — | — |
| N058 | `isSelectTick` | — | — | — | — | — | — | — |
| N059 | `isSelectFlag` | — | — | — | — | — | — | — |
| N060 | `revisedTime` | — | — | — | — | — | — | — |
| N061 | `revisedDate` | — | — | — | — | — | — | — |
| N062 | `isInterpretedMetadata` | — | — | — | — | — | — | — |

### AZ1002

| Code | SQL property | MASTER | Other inputs | App schema role | DbFixFields | Java consumer | Java edit | BDK generator |
|---|---|---|---|---|---|---|---|---|
| A000 | `fieldKey` | — | — | identity | — | — | — | Yes |
| A001 | `fieldDesc` | Yes | CREATE, CLEARF, GUIDE1 | column label (not DDL) | — | Yes | MASTER | Yes |
| A002 | `fieldTypeId` | Yes | CREATE, ADMINS, W00001, CLEARF | type fallback; CT conflict check | Yes | Yes | MASTER | Yes |
| A003 | `sqlName` | Yes | CREATE, ADMINS, W00001, FORMAT, GUIDE1 | DDL column name | Yes | Yes | MASTER | Yes |
| A004 | `fieldRuleId` | — | — | — | — | — | — | — |
| A006 | `inputMask` | — | CREATE, ADMINS, W00001 | — | — | — | — | — |
| A007 | `outputMask` | — | CREATE, ADMINS, W00001 | — | — | Yes | — | Yes |
| A009 | `browserLabel` | — | CREATE, ADMINS, W00001, FORMAT | — | — | — | — | — |
| A010 | `editLabel` | — | CREATE, ADMINS, W00001, FORMAT | — | — | — | — | — |
| A012 | `defaultValue` | — | ADMINS, W00001 | — | Yes | Yes | — | Yes |
| A014 | `secureLevel` | — | — | — | — | — | — | — |
| A015 | `lookupId` | — | CREATE, ADMINS, W00001 | — | — | — | — | — |
| A016 | `sQLDataType` | — | GUIDE1 | DDL type | — | Yes | — | — |
| A017 | `relatedModule` | Yes | CREATE, ADMINS, W00001 | — | — | Yes | MASTER | Yes |
| A018 | `relatedTableId` | Yes | CREATE, ADMINS, W00001 | — | — | Yes | MASTER | Yes |
| A019 | `matchForDefaults` | — | — | — | — | — | — | — |
| A020 | `keySegment1` | Yes | CREATE, ADMINS, W00001 | — | — | Yes | MASTER | — |
| A021 | `keySegment2` | Yes | CREATE, ADMINS, W00001 | — | — | Yes | MASTER | — |
| A022 | `keySegment3` | Yes | CREATE, ADMINS, W00001 | — | — | Yes | MASTER | — |
| A023 | `keySegment4` | Yes | CREATE, ADMINS, W00001 | — | — | Yes | MASTER | — |
| A025 | `browserLabelAttributeId` | — | CREATE, ADMINS, W00001 | — | — | — | — | — |
| A026 | `editLabelAttributeId` | — | CREATE, ADMINS, W00001 | — | — | — | — | — |
| A028 | `labelTerminateCharacter` | — | — | — | — | — | — | — |
| A029 | `controlTypeId` | — | CREATE, ADMINS, W00001 | — | — | Yes | — | Yes |
| A031 | `browserDataAttribute` | — | CREATE, ADMINS, W00001 | — | — | — | — | — |
| A032 | `editDataAttribute` | — | CREATE, ADMINS, W00001 | — | — | — | — | — |
| A034 | `fieldGroup` | — | CREATE, ADMINS, W00001 | — | — | — | MASTER | Yes |
| A035 | `javaFormatMask` | — | — | — | — | Yes | — | Yes |
| A037 | `workfloLabel` | — | CREATE, ADMINS, W00001, FORMAT | — | — | Yes | — | — |
| A039 | `formatTag` | — | CREATE, ADMINS, W00001, FORMAT | — | — | — | — | — |
| A041 | `fontstyleId` | — | CREATE, ADMINS, W00001, FORMAT | — | — | — | — | — |
| A042 | `screenLayout` | — | — | — | — | — | — | — |
| A043 | `formatTagsId` | Yes | CREATE, ADMINS, W00001, FORMAT | — | — | — | MASTER | — |
| A044 | `fontfaceId` | — | — | — | — | — | — | — |
| A046 | `userHelp` | Yes | — | — | — | Yes | MASTER | — |
| A047 | `schemaNote` | — | ADMINS, W00001 | — | — | — | — | Yes |
| A048 | `hoverText` | — | ADMINS, W00001 | — | — | Yes | — | — |
| A050 | `booleanTrueBackGroundColor` | — | FORMAT | — | — | — | — | — |
| A051 | `booleanFalseBackGroundColor` | — | FORMAT | — | — | — | — | — |
| A052 | `booleanBackgroundDefault` | — | FORMAT | — | — | — | — | — |
| A053 | `backroundDefaultColor` | — | FORMAT | — | — | Yes | — | — |
| A054 | `foregroundDefaultColor` | — | FORMAT | — | — | Yes | — | — |
| A055 | `borderDefaultColor` | — | FORMAT | — | — | — | — | — |
| A058 | `nativeColumnDefinition` | — | — | — | — | — | — | — |
| A060 | `siteId` | — | — | — | — | — | — | — |
| A061 | `legacy_A061` | — | — | — | — | — | — | — |
| A062 | `revisedBy` | — | — | — | — | — | — | — |
| C000 | `moduleId` | Yes | CREATE, ADMINS, W00001, CLEARF, GUIDE1 | identity | Yes | Yes | MASTER | — |
| C001 | `tableId` | Yes | CREATE, ADMINS, W00001, CLEARF, GUIDE1 | identity | Yes | Yes | MASTER | — |
| C002 | `fieldId` | Yes | CREATE, ADMINS, W00001, CLEARF, GUIDE1 | identity | Yes | Yes | MASTER | — |
| N000 | `absolutePositionInAFile` | — | — | — | — | — | — | — |
| N001 | `minimumLength` | — | CREATE, ADMINS, W00001 | — | — | — | — | — |
| N002 | `maximumLength` | Yes | CREATE, ADMINS, W00001, GUIDE1 | DDL width/precision | Yes | Yes | MASTER | Yes |
| N003 | `beginSubstring` | — | CREATE, ADMINS, W00001 | record codec key slicing | — | — | — | — |
| N004 | `fieldLength` | — | CREATE, ADMINS, W00001 | record codec key slicing | Yes | Yes | — | Yes |
| N005 | `dataPrecision` | Yes | CREATE, ADMINS, W00001, GUIDE1 | DDL scale/time precision | Yes | Yes | MASTER | — |
| N006 | `paddingChr` | — | — | — | — | — | — | — |
| N008 | `isIndex` | — | CREATE, ADMINS, W00001 | — | — | — | — | — |
| N009 | `noDefault` | — | ADMINS, W00001 | — | — | — | — | — |
| N010 | `defaultData` | — | ADMINS, W00001 | — | — | — | — | — |
| N011 | `forceDefault` | — | ADMINS, W00001 | — | — | — | — | — |
| N012 | `isLogChanges` | — | — | — | — | Yes | — | — |
| N014 | `isJava` | Yes | CREATE, ADMINS, W00001 | — | Yes | Yes | MASTER | Yes |
| N016 | `isBrowserColumnEdit` | — | ADMINS, W00001 | — | — | — | — | — |
| N017 | `isRemoveField` | — | CREATE, ADMINS, W00001 | — | — | Yes | — | — |
| N018 | `isUpdateLabels` | — | CREATE, ADMINS, W00001, FORMAT | — | — | — | — | — |
| N019 | `isLookupColumnEdit` | — | CREATE, ADMINS, W00001 | — | — | — | — | — |
| N021 | `isValidate` | Yes | — | — | — | — | MASTER | — |
| N022 | `cellWidth` | — | CREATE, ADMINS, W00001, FORMAT | — | — | — | — | — |
| N023 | `fontSize` | — | CREATE, ADMINS, W00001, FORMAT | — | — | — | — | — |
| N024 | `isOkForUpdates` | — | ADMINS, W00001, FORMAT | — | — | — | — | — |
| N025 | `editScreenWidth` | — | FORMAT | — | — | — | — | — |
| N027 | `isHidden` | Yes | — | — | — | Yes | MASTER | — |
| N028 | `isSelectTick` | — | — | — | — | — | — | — |
| N029 | `isSelectFlag` | — | — | — | — | — | — | — |
| N030 | `revisedTime` | — | — | — | — | — | — | — |
| N031 | `revisedDate` | — | — | — | — | — | — | — |
| N033 | `isInterpretedMetadata` | — | — | — | — | — | — | — |

Retired serialized schema properties, AZ1001 A008 `nativeTableDefinition` and AZ1002 A058 `nativeColumnDefinition`, should not be reintroduced as the schema editor. Current schema authority is the ordinary dictionary plus normalized SQL attributes.

## Suggested next editor pass

1. Keep identity and description at the top. Provide a SQL/type section showing effective type, length, precision and default, with an advanced explicit-override expander.
2. Add key settings conditionally for key fields; infer simple values while retaining the legacy values required by Java. Keep operational last-key state separate from ordinary configuration.
3. Add presentation and Java behavior groups for detected formatting, control, hover/color and logging settings; preserve values even if the app renders them differently.
4. Provide native SQL attribute editing through metadata-backed child records instead of introducing another serialized schema definition. Mark inferred values and overrides clearly.
5. Validate any inference against both compiler outputs before offering a metadata backfill. No inference/backfill, editor redesign or Java conversion is performed by this comparison.

## Evidence and limits

App source checkpoint: `b4c34a9`. Audit generated at 2026-11-03T03:48:17.249056+00:00; metadata revision token `90491c58a6516927a5df089fe74552ece1ba2b593eb430557a1be770fdf1bd3c`.

`validation/table-field-schema-comparison.json` contains the per-property control IDs, enabled/hidden/conditional configuration, schema role, Java/generated-screen/DbFixFields references (up to 12 examples per category), direct reference totals, and BDK evidence. `tools/audit_table_field_schema_usage.py` regenerates it using the configured application database and `--java-source /home/devuser/beyondrelations-workflo/src/main/java`.

The scan covers all 2,433 available Java source files rather than proving runtime reachability. The generated `editAZ1001MASTER.java` has 13 distinct own-table controls, and `editAZ1002MASTER.java` has 20; those match the current MASTER metadata control sets. A separate generated `editAZ1001JAVAED.java` was not found. It resolves typed bean variable names, getter/setter names, public C/A/N members and bean SQL-name constants. Reflection, dynamically assembled SQL names, untyped aliases, generated code not present on disk, and dynamic BDK array indexes may escape it. The two beans' own serialization/accessor code is excluded as structural evidence; own metadata editor/browser/lookup references are reported separately so merely displaying a field is not mistaken for a runtime consumer. Reviewed FF/JF_FF/RFF table aliases and DD/J_DD/JF_DD/JF_DDD/J_DDD/OCFIELD/OC_FIELD field aliases are recognized in AZBEAN/AZJAVA/AZJFRM/AZJBRO sources; other aliases and dynamic indexes are not exhaustively resolved. Generator evidence includes settings baked into generated Java, which need not have a runtime bean getter call. No field should be removed solely because this report lacks a consumer.
