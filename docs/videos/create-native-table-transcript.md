# Create a native table through the BDK interface

Actual local browser recording. Narration is synthesized locally with eSpeak NG. Save/menu waits are shortened and playback is paced to the narration; no creation steps are substituted with API or SQL scripts.

## Create the table definition

00:00:00.000 – 00:00:20.957

Start in the Tables browser and choose Create record. The first tab contains the table title and SQL name. Enter an unused table ID. The description suggests a camel case SQL name, and Java participation defaults on. Saving stores metadata; it does not create the SQL table yet.

## Review the editor sections

00:00:20.957 – 00:00:37.900

Definition contains the schema inputs. Behavior contains Java and application behavior settings. Appearance holds presentation settings that do not affect SQL. Older BDK settings remain on Legacy. Their saved values have been preserved.

## Add the primary key

00:00:37.900 – 00:00:58.666

Create the first field with ID C000. C fields form the ordered primary key. Stock code is a character field with a maximum length of twelve. The SQL name, SQL base type, required flag, Java key width, and first key position are inferred. Explicit choices remain editable.

## Add a description field

00:00:58.666 – 00:01:18.466

A001 is a normal text field. Set the description and an eighty character maximum. The semantic field type supplies VARCHAR, so there is no need to enter a second SQL type. The default is an empty string. Keep Explicit SQL type off unless you intentionally need an override.

## Add quantity and its default

00:01:18.466 – 00:01:42.005

N001 is the quantity field. Choose semantic type N2, set length nine and precision two, and enter a default of five. Both the app and DbFixFields use length plus one for decimal precision, so this becomes DECIMAL ten comma two. Infer SQL default makes the literal five a physical SQL default as well as a screen default.

## Add a long text field

00:01:42.005 – 00:02:04.617

Add Notes as A002 with semantic type CT. CT infers TEXT, matching DbFixFields. TEXT does not use a character width in its SQL declaration and has no literal SQL default. The help popup explains the settings. Expressions and backend calls are never copied into SQL as executable defaults.

## Create the native SQL schema

00:02:04.617 – 00:02:24.109

Return to Tables, select the new definition, and choose Update schema. The backend reads the saved dictionary, declares native storage and creates the table. Key count and total key width are inferred from the saved C fields. Unsafe changes to an existing schema are reported rather than forced.

## Build the browser and editor

00:02:24.109 – 00:02:43.541

Choose Build interface. This local generator creates ordinary BDK browser, column, screen and toolbar records. The result uses the standard renderer and writer. It also adds a Studio menu link. Running the generator again preserves existing layout edits and appends missing fields.

## Open the generated browser

00:02:43.541 – 00:03:01.830

The new browser appears under Design and administration. It starts empty and displays the generated columns. Create record opens its generated editor. This uses the same metadata-based path as the other screens, with Java-compatible Create and Edit toolbar class records.

## Save the first stock record

00:03:01.830 – 00:03:17.813

Enter a unique stock code and an item description. Quantity already shows the inferred default of five. Add a note and save. This inserts a real native SQL row through the generated editor. Reopening it verifies that the values persist.

## Add another record and check the browser

00:03:17.813 – 00:03:43.847

Create a second record with a different key and quantity. Then return to the browser to see both saved records. The verification also reads SQL independently and compares the resulting column types, key requirements and defaults with the SQL emitted by the original DbFixFields method in an isolated Java harness. Java adds an ap prefix; the app uses the saved native SQL name.
