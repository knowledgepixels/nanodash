# Datatype picker for literal placeholders

**Status:** ✅ Implemented. Needs nanopub-java 1.104.0 or later
([Nanopublication/nanopub-java#270](https://github.com/Nanopublication/nanopub-java/pull/270)).

## What it is for

A literal placeholder can list more than one datatype:

```
sub:value a nt:LiteralPlaceholder ;
    nt:hasDatatype xsd:string, xsd:integer, xsd:decimal, xsd:boolean ;
    rdfs:label "value" .
```

A value of any of them fits the placeholder. This is for templates that take values of
mixed types in one repeatable statement, such as statements taken from an RDF dump: one
statement shape, `<subject> <predicate> "literal"`, where the literal has whatever
datatype the dump gives it.

Before, a placeholder kept only one of the datatypes it declared, so a template like this
took values of that datatype only, and a nanopublication with values of the others did
not comply with it.

## In the template engine (nanopub-java)

- `Template.getPossibleDatatypes(iri)` gives the declared datatypes when there are
  several, and `isDatatypeSelectable(iri)` says whether there are. `getDatatype(iri)`
  gives the default: `xsd:string` where it is listed, and otherwise the first in IRI
  order.
- A literal of any listed datatype matches the placeholder, and its text is checked
  against the lexical space of its own datatype.
- A fill value (`RawValue`) carries the datatype chosen. Without one the default is
  taken; one that is not listed is refused.
- As a parameter, the datatype goes under the placeholder's name followed by
  `__datatype`, next to `__lang` for the language: `param_value__datatype=xsd:integer`.
  A full IRI or an `xsd:` name is taken.

Date placeholders, which already pick a datatype by what is entered, and placeholders
whose language is picked are left as they were.

## In the form

- `ValueItem` gives such a placeholder a text field (`LiteralTextfieldItem`) or a
  text area (`LiteralTextareaItem`) whatever its default datatype is, and the field
  shows a dropdown of the listed datatypes next to the text instead of the fixed
  datatype label.
- The dropdown's model sits in the component models under the placeholder's key
  followed by `__datatype` (`TemplateContext.getDatatypeModelKey`), after any
  repetition suffix, as the language picker's `__lang` model does. `StatementItem`
  moves and removes it with the text when a repetition is removed.
- It starts with the datatype the parameter or the source nanopublication gives, if
  it is listed, and otherwise with the default.
- The text is checked against the datatype picked (`TextValidator`), and
  `FormRequest` passes the datatype picked to the filler with the text.
- Filling from an existing nanopublication (`SourceFill`) takes the datatype of each
  literal into the dropdown, so a new version keeps it.

Viewing needed no change: `ViewFill` matches through nanopub-java, and `ReadonlyItem`
shows the datatype of the literal itself.

## Old clients

A Nanodash on an older nanopub-java reads such a placeholder as having one of its
datatypes, and offers only that one in the form.
