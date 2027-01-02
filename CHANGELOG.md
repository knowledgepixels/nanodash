## [5.29.3](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.29.2...nanodash-5.29.3) (2027-01-02)

### Bug Fixes

* **core-deps:** update dependency org.nanopub:nanopub to v1.111.1 ([00ec257](https://github.com/knowledgepixels/nanodash/commit/00ec2578518cdeb7190e412e0e8a54f7c0ab85ed))
* **ui:** show links in HTML content as links, and line the content up ([9fc789e](https://github.com/knowledgepixels/nanodash/commit/9fc789ed45f5ac948fad1ea79072be53d401eb78)), closes [#1015](https://github.com/knowledgepixels/nanodash/issues/1015)

### General maintenance

* setting next snapshot version [skip ci] ([1d1aebc](https://github.com/knowledgepixels/nanodash/commit/1d1aebc2efcc69ec5f123bfa7758da6e9edb2af2))

## [5.29.2](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.29.1...nanodash-5.29.2) (2027-01-01)

### Bug Fixes

* **backup-keys:** verify the target servers and let their key only add backups ([e54d97f](https://github.com/knowledgepixels/nanodash/commit/e54d97fa6618627de12e2425514e117834110463))
* **core-deps:** update dependency org.nanopub:nanopub to v1.111.0 ([291f2e2](https://github.com/knowledgepixels/nanodash/commit/291f2e2f0f30e70f6bb13455a41327b2a6b40450))

### General maintenance

* setting next snapshot version [skip ci] ([bcfcf88](https://github.com/knowledgepixels/nanodash/commit/bcfcf8853d4656d3dae7a0b66ae6a4a7c4cab88d))

## [5.29.1](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.29.0...nanodash-5.29.1) (2026-12-30)

### Bug Fixes

* **connector:** limit how long the overview page waits for its queries ([1d475a8](https://github.com/knowledgepixels/nanodash/commit/1d475a8cf6edfb665d2f1a07f7bcbad93d8b7991))
* **connector:** use the new version of the Data Science reactions query ([f632558](https://github.com/knowledgepixels/nanodash/commit/f632558d292cbbe455e549df7946b8729d643ed0))

### General maintenance

* setting next snapshot version [skip ci] ([78bd24e](https://github.com/knowledgepixels/nanodash/commit/78bd24eb750f10e7e675c2f373b4f17656d054c5))

## [5.29.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.28.1...nanodash-5.29.0) (2026-12-30)

### Features

* **views:** download network views and SVG views as SVG ([a1ff45f](https://github.com/knowledgepixels/nanodash/commit/a1ff45f24ba15b740959837698d59a3dc7d9e2b3)), closes [#1000](https://github.com/knowledgepixels/nanodash/issues/1000)

### Bug Fixes

* send the pages with a content security policy ([d7f968a](https://github.com/knowledgepixels/nanodash/commit/d7f968ae4bf7f9e71985363b77e9169735d2f4ea))

### General maintenance

* setting next snapshot version [skip ci] ([83639b8](https://github.com/knowledgepixels/nanodash/commit/83639b89f0f82d66b37e50422ff63b7819eed5c8))

## [5.28.1](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.28.0...nanodash-5.28.1) (2026-12-28)

### Bug Fixes

* **backup-keys:** encrypt the archive as it is written ([42ad2ab](https://github.com/knowledgepixels/nanodash/commit/42ad2ab820cb9fa8a03ba16427d8d6d05496cb6c))
* harden request handling and the display of content from nanopublications ([be72f8f](https://github.com/knowledgepixels/nanodash/commit/be72f8f6205dc4e4b7315a62b70fbbf1a5ded09e))
* **publish:** follow postpub-redirect-url to other sites too ([43597fa](https://github.com/knowledgepixels/nanodash/commit/43597fa58bb5a1fa7a0fefd97164b315004b97a0))

### General maintenance

* setting next snapshot version [skip ci] ([e120075](https://github.com/knowledgepixels/nanodash/commit/e1200752a850aba9cfecb9b91fe2fa348dc0c707))

## [5.28.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.27.0...nanodash-5.28.0) (2026-12-23)

### Features

* space-governed versions of queries ([4af14de](https://github.com/knowledgepixels/nanodash/commit/4af14deaad81d487d74dd58fa226409eb4480000)), closes [#829](https://github.com/knowledgepixels/nanodash/issues/829)
* **threads:** offer the start actions as buttons in an empty thread view ([311f068](https://github.com/knowledgepixels/nanodash/commit/311f0683d53ef0c3ce09380fe9b865648527396c))

### Dependency updates

* **core-deps:** update dependency de.agilecoders.wicket.webjars:wicket-webjars to v4.0.17 ([874b166](https://github.com/knowledgepixels/nanodash/commit/874b1669f64f1b3331560ef8056e6a0a64e64579))
* **core-deps:** update dependency org.webjars.npm:trix to v2.1.21 ([5e06cf7](https://github.com/knowledgepixels/nanodash/commit/5e06cf7a8e51c6cca93374d143465c421fd83892))
* **core-deps:** update dependency tools.jackson.dataformat:jackson-dataformat-yaml to v3.3.1 ([396829d](https://github.com/knowledgepixels/nanodash/commit/396829d94fdda590de5208726a05b83820345c27))
* **deps:** update tomcat docker tag to v11.0.30 ([ecd3006](https://github.com/knowledgepixels/nanodash/commit/ecd3006624a55c1c6ee184fcfa532ee4ad3bcf5f))

### Bug Fixes

* **cache:** pause a query that keeps failing for different parameters ([0d22cee](https://github.com/knowledgepixels/nanodash/commit/0d22cee99a72e87b605aa492ada68777dbe65ee9))
* **core-deps:** update dependency org.nanopub:nanopub to v1.107.1 ([68bd7ea](https://github.com/knowledgepixels/nanodash/commit/68bd7eaf7251685b217fd4cddd17c2179e256b05))

### Documentation

* name the current version of the query template ([22a5d61](https://github.com/knowledgepixels/nanodash/commit/22a5d6127d8bf50d546401be3f3d46c325b08588))

### Tests

* **deps:** update dependency org.apache.wicket:wicket-tester to v10.13.0 ([2052a87](https://github.com/knowledgepixels/nanodash/commit/2052a87a52f8bb20c696096f2fb3f1d583a9b3cd))
* **deps:** update mockito monorepo to v5.25.0 ([5297db4](https://github.com/knowledgepixels/nanodash/commit/5297db44eaebd92c924f469c6db95dd81a9eef2a))

### Build and continuous integration

* **deps:** update dependency com.google.cloud.tools:jib-maven-plugin to v3.5.4 ([6f0f142](https://github.com/knowledgepixels/nanodash/commit/6f0f14259fdd6fee024adc30245ac309c5029902))
* **deps:** update dependency node to v26 ([1dfa081](https://github.com/knowledgepixels/nanodash/commit/1dfa081769eb7044f90f77b5fce503701f776fe1))

### General maintenance

* setting next snapshot version [skip ci] ([b5ad15e](https://github.com/knowledgepixels/nanodash/commit/b5ad15ea3a6957f0ff46591f6ccff125c55ac8ed))

## [5.27.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.26.0...nanodash-5.27.0) (2026-12-16)

### Features

* **forms:** keep the format a text field asks for in view while typing ([c8b0610](https://github.com/knowledgepixels/nanodash/commit/c8b0610ae53656e833c3b2d5c515124d88270d25))
* **forms:** pick the datatype of a literal whose placeholder lists several ([1b197e8](https://github.com/knowledgepixels/nanodash/commit/1b197e82c2eddd870e051c93cb01c240fee2e899)), closes [Nanopublication/nanopub-java#270](https://github.com/Nanopublication/nanopub-java/issues/270)
* **parts:** lead a part page with the description its definition declares ([950c8a6](https://github.com/knowledgepixels/nanodash/commit/950c8a61cb283c193fc161072247f31f22be19f0))
* **views:** set paragraph views in a readable column, with their contents beside ([e4d5e1a](https://github.com/knowledgepixels/nanodash/commit/e4d5e1a8f77db55db68b779f87299f2b2ad1e1b9))

### Dependency updates

* **core-deps:** update dependency org.nanopub:nanopub to v1.104.0 ([446a3fe](https://github.com/knowledgepixels/nanodash/commit/446a3fe1c71034fe7a6e6530a120f2ba012ab603)), closes [Nanopublication/nanopub-java#270](https://github.com/Nanopublication/nanopub-java/issues/270)

### Bug Fixes

* **parts:** keep a part's definition to the resource it is shown under ([82134d8](https://github.com/knowledgepixels/nanodash/commit/82134d86ccd32dab2c0ebae4be06c22cc50b24fe))
* **views:** keep page-filled parameters out of the form on the results page ([3f2664a](https://github.com/knowledgepixels/nanodash/commit/3f2664afd40db1968d83503815b1c695ba630390))

### Documentation

* **forms:** the datatype picker needs nanopub-java 1.104.0 ([4bd59a1](https://github.com/knowledgepixels/nanodash/commit/4bd59a15fa018a1c433e426ded1e21d2994c8d3b))

### Build and continuous integration

* **deps:** update dependency node to v24.24.0 ([ea5c780](https://github.com/knowledgepixels/nanodash/commit/ea5c780bd7bb101ff857feabdd696df8f57341e6))

### General maintenance

* setting next snapshot version [skip ci] ([38e2173](https://github.com/knowledgepixels/nanodash/commit/38e2173009bfe0c4e62ab8ae340ac6100861269e))

## [5.26.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.25.1...nanodash-5.26.0) (2026-12-09)

### Features

* **views:** show a view's result as pins on a map ([45d5b3c](https://github.com/knowledgepixels/nanodash/commit/45d5b3c047b3c78e555f6c73a91d6c47d0468fc4)), closes [#971](https://github.com/knowledgepixels/nanodash/issues/971)

### Bug Fixes

* **parts:** head a part page with its English label, not the first one stated ([066e599](https://github.com/knowledgepixels/nanodash/commit/066e59938f41221dfb8295554971fcfa05795d6c))

### Documentation

* **views:** an instance without map views shows an error line, it does not skip them ([b1b409e](https://github.com/knowledgepixels/nanodash/commit/b1b409e260dec3ad7061e3235645bab314b49e62)), closes [#971](https://github.com/knowledgepixels/nanodash/issues/971)

### Build and continuous integration

* **deps:** update actions/setup-node action to v7.2.0 ([4418d42](https://github.com/knowledgepixels/nanodash/commit/4418d421e091fc46ad6bbe5b54b8a35535d98d99))

### General maintenance

* setting next snapshot version [skip ci] ([aa4170c](https://github.com/knowledgepixels/nanodash/commit/aa4170c7661cd33bf2ed60d8c55707f359c7f393))

### Refactoring

* **versions:** separate the version resolution rule from its lookups ([4fbb26a](https://github.com/knowledgepixels/nanodash/commit/4fbb26a329b5142493a47804165a36709a8cd034)), closes [#968](https://github.com/knowledgepixels/nanodash/issues/968)
* **versions:** use the version resolution rule of nanopub-java ([27f26d0](https://github.com/knowledgepixels/nanodash/commit/27f26d031167f7a4368230d69332f653c1320610)), closes [#968](https://github.com/knowledgepixels/nanodash/issues/968)

## [5.25.1](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.25.0...nanodash-5.25.1) (2026-12-03)

### Bug Fixes

* **threads:** let "continue this thread" show the thread from that response on ([d71b505](https://github.com/knowledgepixels/nanodash/commit/d71b505f2450f12c1cf3837816c30e9266f09a22))

### General maintenance

* setting next snapshot version [skip ci] ([70c2942](https://github.com/knowledgepixels/nanodash/commit/70c2942a33a2d74f03b099cb79e3ecdf680c40e6))

## [5.25.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.24.0...nanodash-5.25.0) (2026-12-02)

### Features

* **ui:** copy button in front of the IRI in hover-over boxes ([e9842d7](https://github.com/knowledgepixels/nanodash/commit/e9842d777f583aef4cf6aac4349a91b33643c183))

### Dependency updates

* **core-deps:** update dependency org.commonmark:commonmark to v0.33.0 ([08fc867](https://github.com/knowledgepixels/nanodash/commit/08fc8678e2405a9bdfa1e938e688484be1dec6d0))
* **core-deps:** update dependency org.nanopub:nanopub to v1.102.1 ([1237acd](https://github.com/knowledgepixels/nanodash/commit/1237acd591f5e34ed061ee4759529dcd96130f09))

### Bug Fixes

* **explore:** show a thing whose IRI ends in an artifact code as minted ([#961](https://github.com/knowledgepixels/nanodash/issues/961)) ([2e01a70](https://github.com/knowledgepixels/nanodash/commit/2e01a70c1651ac0ebc03a5aef756f3db5c9d4e8e))

### General maintenance

* setting next snapshot version [skip ci] ([cb232e5](https://github.com/knowledgepixels/nanodash/commit/cb232e5ee5cc4c6a8ddc3391b842db2143cb6f61))

## [5.24.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.23.2...nanodash-5.24.0) (2026-11-28)

### Features

* check a new-URI identifier while it is typed ([#713](https://github.com/knowledgepixels/nanodash/issues/713)) ([91ccf90](https://github.com/knowledgepixels/nanodash/commit/91ccf909cb8262b2b69f71699b1e84f2a94c8116))

### Dependency updates

* **core-deps:** update dependency org.nanopub:nanopub to v1.102.0 ([4c52829](https://github.com/knowledgepixels/nanodash/commit/4c52829e1a294b307765093cff8dfe889be2ac0a)), closes [Nanopublication/nanopub-java#249](https://github.com/Nanopublication/nanopub-java/issues/249) [#248](https://github.com/knowledgepixels/nanodash/issues/248)

### Bug Fixes

* show a date and time without timezone in a date field ([c3f75ba](https://github.com/knowledgepixels/nanodash/commit/c3f75ba46f9102239037c1edf70ee6110ef6e000))

### Tests

* set the user in the form test of template defaults ([97906b0](https://github.com/knowledgepixels/nanodash/commit/97906b08428bf6ac719dedeffced208710b3ed27))
* use the library's new-URI placeholder type after [#903](https://github.com/knowledgepixels/nanodash/issues/903) ([50365f9](https://github.com/knowledgepixels/nanodash/commit/50365f9d6b2b2850ce95b1d1bffd295b0f0a4a79)), closes [#939](https://github.com/knowledgepixels/nanodash/issues/939)

### General maintenance

* setting next snapshot version [skip ci] ([6e15da5](https://github.com/knowledgepixels/nanodash/commit/6e15da57d1e7562078935d3199dbbde301c25e56))

### Refactoring

* check fields and fill in defaults with nanopub-java ([#936](https://github.com/knowledgepixels/nanodash/issues/936)) ([4ec2d3a](https://github.com/knowledgepixels/nanodash/commit/4ec2d3a978031d88d6843c902cc6fb6cd9b79b7b)), closes [Nanopublication/nanopub-java#249](https://github.com/Nanopublication/nanopub-java/issues/249)
* make the form's nanopublications with nanopub-java's filler ([#936](https://github.com/knowledgepixels/nanodash/issues/936)) ([4c6ca6b](https://github.com/knowledgepixels/nanodash/commit/4c6ca6b8a8b655e320ea19087142af0fc3af87e3))
* name the dct:isVersionOf target the version-independent IRI ([#830](https://github.com/knowledgepixels/nanodash/issues/830)) ([1d21f0b](https://github.com/knowledgepixels/nanodash/commit/1d21f0b801aa05ced8371109cfbc353f0d0fce5c)), closes [#906](https://github.com/knowledgepixels/nanodash/issues/906) [#906](https://github.com/knowledgepixels/nanodash/issues/906) [Nanopublication/nanopub-java#248](https://github.com/Nanopublication/nanopub-java/issues/248)
* **publish:** fill the form from a nanopublication with nanopub-java ([#936](https://github.com/knowledgepixels/nanodash/issues/936)) ([8d6ed7f](https://github.com/knowledgepixels/nanodash/commit/8d6ed7f469cd36565f4258e2732cb6efb3a26d2d))
* **view:** show a nanopublication with nanopub-java's matcher ([#936](https://github.com/knowledgepixels/nanodash/issues/936)) ([90ef428](https://github.com/knowledgepixels/nanodash/commit/90ef4289a936d2a5f050bac7a77884a9f9dc5bd5))

## [5.23.2](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.23.1...nanodash-5.23.2) (2026-11-27)

### Dependency updates

* **core-deps:** update dependency org.nanopub:nanopub to v1.98.1 ([1673ca5](https://github.com/knowledgepixels/nanodash/commit/1673ca51382e5547ea866aff48730ada5c013cc7))
* **core-deps:** update dependency org.nanopub:nanopub to v1.98.2 ([444780c](https://github.com/knowledgepixels/nanodash/commit/444780c6310f4df9df722506ddb9746735288b69))

### Bug Fixes

* **publish:** let the compliance check retrieve templates named by their node ([594de21](https://github.com/knowledgepixels/nanodash/commit/594de216ea739d54ebbd55d91a01ab47cb1742f5))

### General maintenance

* setting next snapshot version [skip ci] ([673dbcd](https://github.com/knowledgepixels/nanodash/commit/673dbcdb055b54a01f16a8a66e22b4e5ef4e4c72))

### Refactoring

* **publish:** make each nanopublication with nanopub-java too, and log where they differ ([#936](https://github.com/knowledgepixels/nanodash/issues/936)) ([f540971](https://github.com/knowledgepixels/nanodash/commit/f540971c181184f5d195ad8db735f5f1c11dac40))

## [5.23.1](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.23.0...nanodash-5.23.1) (2026-11-23)

### Dependency updates

* **core-deps:** update dependency org.nanopub:nanopub to v1.97.1 ([b01a2df](https://github.com/knowledgepixels/nanodash/commit/b01a2df32eabe383ad9d3901d9db67966dbaeb7e))
* **deps:** update dependency maven to v3.10.2 ([df81dce](https://github.com/knowledgepixels/nanodash/commit/df81dce70f3b975f28b5fb4954a0e05864d4271e))

### Bug Fixes

* **actions:** offer override only for nanopubs with an identity to keep ([4790213](https://github.com/knowledgepixels/nanodash/commit/4790213480ca3131e0a598dd8e7ddec468e32bab)), closes [#920](https://github.com/knowledgepixels/nanodash/issues/920) [#944](https://github.com/knowledgepixels/nanodash/issues/944)
* **forms:** don't mark an emptied required field while typing ([220f07a](https://github.com/knowledgepixels/nanodash/commit/220f07a0cd97fec10f318a730599d41f2dc3b51f))
* **threads:** keep inline response forms in the thread view ([dd3d87d](https://github.com/knowledgepixels/nanodash/commit/dd3d87daa8b74984549c02270ba3451b816e42dd)), closes [#937](https://github.com/knowledgepixels/nanodash/issues/937) [#938](https://github.com/knowledgepixels/nanodash/issues/938)

### Build and continuous integration

* **deps:** update actions/setup-java action to v6.3.0 ([61aab21](https://github.com/knowledgepixels/nanodash/commit/61aab2108db45f2a7d21bc5d1436e7693f43218e))

### General maintenance

* setting next snapshot version [skip ci] ([b21e10f](https://github.com/knowledgepixels/nanodash/commit/b21e10f02ba5c6266168d60615cf4f695cf734ba))

### Refactoring

* **template:** use the template model of nanopub-java ([0160780](https://github.com/knowledgepixels/nanodash/commit/01607806300fc93ce24f90a2d908e366fe2791f4)), closes [#936](https://github.com/knowledgepixels/nanodash/issues/936)

## [5.23.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.22.3...nanodash-5.23.0) (2026-11-18)

### Features

* **home:** add a jump-to bar and a login button to the home page ([7bd0990](https://github.com/knowledgepixels/nanodash/commit/7bd0990e484419a6c17108d1aa5b5cbc42198556))
* **home:** leave the first group of views out of the jump-to bar ([3ad6614](https://github.com/knowledgepixels/nanodash/commit/3ad66143ac82ff2993925c2956d20a08f3a4e789))
* **views:** label template links with the template's own label ([719df70](https://github.com/knowledgepixels/nanodash/commit/719df7030f187d0ca3c0ce6a3abb6a4791abb568))
* **views:** let a view display open its part pages to parts defined by anyone ([e501afd](https://github.com/knowledgepixels/nanodash/commit/e501afdf946598e2c6a0cbbcb9ceaf992567b1a3))

### Dependency updates

* **core-deps:** update dependency io.github.openhtmltopdf:openhtmltopdf-pdfbox to v1.1.114 ([0d7b4c5](https://github.com/knowledgepixels/nanodash/commit/0d7b4c5622e798635f341073b5f64bae99b236cb))
* **core-deps:** update nanopub to 1.96.0, wicket to 10.12.0 and two more ([0e34a43](https://github.com/knowledgepixels/nanodash/commit/0e34a43f5ee4b5ae089d2a6e840e2d123cfaa350))
* **deps:** update dependency maven to v3.10.1 ([9f2ec99](https://github.com/knowledgepixels/nanodash/commit/9f2ec996602596cbfe2b2f9dbe0ad7cada3ec6b7))

### Bug Fixes

* **api-cache:** wait as long as a refusing query server asks ([#889](https://github.com/knowledgepixels/nanodash/issues/889)) ([16e8bca](https://github.com/knowledgepixels/nanodash/commit/16e8bca66fa95002c78f100650f1c0e9303f0739))
* handle query responses the service didn't answer ([#916](https://github.com/knowledgepixels/nanodash/issues/916)) ([1b07819](https://github.com/knowledgepixels/nanodash/commit/1b0781946f0a5e023b0ca7d156994e30cd79f278))
* **publish:** say which template could not be loaded instead of failing ([7ff6cd9](https://github.com/knowledgepixels/nanodash/commit/7ff6cd9ac0e63f5e874f5af89c12fd323c66e0ce))
* **views:** close the gaps in part-definition resolution found in review ([4a0972b](https://github.com/knowledgepixels/nanodash/commit/4a0972bf2006e5eb6d90baf9bf984fd1f146a457)), closes [#934](https://github.com/knowledgepixels/nanodash/issues/934)

### Documentation

* **views:** state the limits of a display's part-definition tier ([e2e5012](https://github.com/knowledgepixels/nanodash/commit/e2e50125ed2cad6167f61446b140f637b74a1a79))

### Build and continuous integration

* **deps:** update dependency semantic-release-preconfigured-conventional-commits to v1.1.159 ([bce66d7](https://github.com/knowledgepixels/nanodash/commit/bce66d7810c1980874ee082893729751399d2bdb))

### General maintenance

* setting next snapshot version [skip ci] ([8c0863c](https://github.com/knowledgepixels/nanodash/commit/8c0863ca1b19387165b2930b96393a0949a01ded))

## [5.22.3](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.22.2...nanodash-5.22.3) (2026-11-13)

### Dependency updates

* **core-deps:** update dependency io.github.openhtmltopdf:openhtmltopdf-pdfbox to v1.1.110 ([b2d89a3](https://github.com/knowledgepixels/nanodash/commit/b2d89a34421f436405734784f4fa1b0d29bdc779))
* **core-deps:** update dependency io.github.openhtmltopdf:openhtmltopdf-pdfbox to v1.1.112 ([2eb0e18](https://github.com/knowledgepixels/nanodash/commit/2eb0e18efe922973033cf0e233471d21d4937607))
* **core-deps:** update dependency tools.jackson.dataformat:jackson-dataformat-yaml to v3.3.0 ([8ea308e](https://github.com/knowledgepixels/nanodash/commit/8ea308ed00e245d3076aa209a6f3ead7e4670527))

### Bug Fixes

* **about:** list introductions that have no timestamp ([b855074](https://github.com/knowledgepixels/nanodash/commit/b85507482c5f3447cf11dbe283803bb04017b112))
* **connector:** give the connector pages the page footer ([0da5a37](https://github.com/knowledgepixels/nanodash/commit/0da5a373d0203b41af7ed586ed14e7526f6f844f))
* **crawler:** don't fail on internal links in view data when crawled ([64e3511](https://github.com/knowledgepixels/nanodash/commit/64e3511f5f3e21c0525e6057f4a0901a6193e1ca)), closes [#804](https://github.com/knowledgepixels/nanodash/issues/804)
* **governance:** follow a hand-over along a supersedes chain into the space's versions ([016f7d4](https://github.com/knowledgepixels/nanodash/commit/016f7d4f0f2c077ea7c0648d555dbfb2feac06ce))
* **links:** use the shared explorable-id check in getPageUrl, and resolve DIDs ([73a474a](https://github.com/knowledgepixels/nanodash/commit/73a474a77c5c642a773055e06df151a2c9108652)), closes [#780](https://github.com/knowledgepixels/nanodash/issues/780) [#655](https://github.com/knowledgepixels/nanodash/issues/655)
* **publish:** only use provenance and pubinfo template links of the right kind ([86dd75a](https://github.com/knowledgepixels/nanodash/commit/86dd75a5d3d470e8463cbe7c93da5aeaa8db29af)), closes [#908](https://github.com/knowledgepixels/nanodash/issues/908)
* refuse to start when the preferences file can't be read ([#905](https://github.com/knowledgepixels/nanodash/issues/905)) ([a405a77](https://github.com/knowledgepixels/nanodash/commit/a405a774e60cfae3df9f34ed0a55111ef246f2b9))
* reject grlc path suffixes in getPageUrl without breaking sub-IRI explore ([38e660b](https://github.com/knowledgepixels/nanodash/commit/38e660b6ac8794f998118bc330a2d1071c6b1ad1)), closes [#780](https://github.com/knowledgepixels/nanodash/issues/780)
* resolve space-governed presets via GovernedVersions ([18b4a71](https://github.com/knowledgepixels/nanodash/commit/18b4a711d373118ea4d9bf734a553e14a0b159d6)), closes [#828](https://github.com/knowledgepixels/nanodash/issues/828)
* **ui:** render emoji in list views monochrome, as in tables ([a301e3a](https://github.com/knowledgepixels/nanodash/commit/a301e3a3c28138f3f7d9e86e229dfae2c358c1c8))

### General maintenance

* setting next snapshot version [skip ci] ([d73f069](https://github.com/knowledgepixels/nanodash/commit/d73f06975f018bba52b2ac4ffc7c2ab78e51868a))

## [5.22.2](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.22.1...nanodash-5.22.2) (2026-11-06)

### Dependency updates

* **core-deps:** update dependency com.google.guava:guava to v33.8.0 ([bbe26f1](https://github.com/knowledgepixels/nanodash/commit/bbe26f177cc88901d563de3a2ad10a31db8d3d34))
* **core-deps:** update dependency de.agilecoders.wicket.webjars:wicket-webjars to v4.0.16 ([b205005](https://github.com/knowledgepixels/nanodash/commit/b2050055091d050823f6bd33896c5022005e9003))
* **core-deps:** update dependency org.commonmark:commonmark to v0.32.0 ([405c221](https://github.com/knowledgepixels/nanodash/commit/405c221ab75581d1da1c63036099acc66189e6a4))
* **core-deps:** update dependency tools.jackson.dataformat:jackson-dataformat-yaml to v3.2.4 ([c8b5b42](https://github.com/knowledgepixels/nanodash/commit/c8b5b427979bc4e017c1708acac259b38873dbb8))

### Bug Fixes

* fetch space root nanopubs together, several at a time ([d720a4c](https://github.com/knowledgepixels/nanodash/commit/d720a4cfdab09fb6c969c088fc41821b6cc3e50e)), closes [#892](https://github.com/knowledgepixels/nanodash/issues/892) [#892](https://github.com/knowledgepixels/nanodash/issues/892)
* load maintained-resource nanopubs off the repository lock ([31775d2](https://github.com/knowledgepixels/nanodash/commit/31775d2039420dbde8a71630bfa6d567ee98f8ed)), closes [#892](https://github.com/knowledgepixels/nanodash/issues/892)
* seed resources from the cache on the update task, off the monitor ([ca67f1e](https://github.com/knowledgepixels/nanodash/commit/ca67f1eec5a0a828f52b73025b75a300743c4eb3)), closes [#892](https://github.com/knowledgepixels/nanodash/issues/892) [#892](https://github.com/knowledgepixels/nanodash/issues/892)

### Documentation

* fix broken Javadoc link and add missing [@param](https://github.com/param) tags ([7048556](https://github.com/knowledgepixels/nanodash/commit/7048556613133b5f86db449c4ecfa4373a39a5e9)), closes [ApiResultComponent#create](https://github.com/knowledgepixels/ApiResultComponent/issues/create)

### Build and continuous integration

* **deps:** update actions/setup-java action to v6.2.0 ([039442d](https://github.com/knowledgepixels/nanodash/commit/039442d2597327b33bc4cd19f678b2ea448bdd40))
* **deps:** update dependency semantic-release-preconfigured-conventional-commits to v1.1.158 ([e5113c4](https://github.com/knowledgepixels/nanodash/commit/e5113c4ddb13f7cdb2dec92af9fe5a1cbb0578b4))
* **renovate:** rebase PRs only on conflict ([4b7d9dd](https://github.com/knowledgepixels/nanodash/commit/4b7d9ddec61533bb5f6810761c7d56aed0bf0d97))

### General maintenance

* setting next snapshot version [skip ci] ([97e5f75](https://github.com/knowledgepixels/nanodash/commit/97e5f7596bebd5b2c908fb6a4fe12d0aaea806ca))

## [5.22.1](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.22.0...nanodash-5.22.1) (2026-11-05)

### Bug Fixes

* back off when a query keeps failing ([#889](https://github.com/knowledgepixels/nanodash/issues/889)) ([266804a](https://github.com/knowledgepixels/nanodash/commit/266804a9b09130aff3125eeae6c4861dd0aec19f))
* **explore:** accept nanopub sub-IRIs in the short form w3id forwards ([938dc36](https://github.com/knowledgepixels/nanodash/commit/938dc368d747ce9367fc46c8c1e8d4d49fc8c8b9))

### General maintenance

* setting next snapshot version [skip ci] ([fd59aa3](https://github.com/knowledgepixels/nanodash/commit/fd59aa3f11709f42e80a8e30b935f5cf8925452d))

## [5.22.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.21.2...nanodash-5.22.0) (2026-11-05)

### Features

* look up guided choices in Europe PMC and NCBI Gene ([158a7f0](https://github.com/knowledgepixels/nanodash/commit/158a7f0a2b6b9be15f6d2bc49ae70aee4701f431))

### Dependency updates

* **core-deps:** define the openjson and wicket-webjars versions as properties ([529016b](https://github.com/knowledgepixels/nanodash/commit/529016bfe4fffd9876dc7d89db9b1a89c18c559f))
* **core-deps:** drop unused opencsv and org.json; declare openjson and wicket-webjars ([a45c994](https://github.com/knowledgepixels/nanodash/commit/a45c99468a8b66c592ef22773c965aec82feb57c))
* **core-deps:** update dependency com.google.code.gson:gson to v2.15.0 ([cb3a52b](https://github.com/knowledgepixels/nanodash/commit/cb3a52b4871794fc4f1eaa8e1dbd7926d44de118))
* **core-deps:** update dependency de.agilecoders.wicket.webjars:wicket-webjars to v4.0.15 ([951a5a6](https://github.com/knowledgepixels/nanodash/commit/951a5a68feb2f186a645eb11e4a27dd588dd2f9c))
* **core-deps:** update dependency io.github.openhtmltopdf:openhtmltopdf-pdfbox to v1.1.105 ([b760f59](https://github.com/knowledgepixels/nanodash/commit/b760f59d6dceaac734f60ece8e36187718848b58))
* **core-deps:** update dependency io.github.openhtmltopdf:openhtmltopdf-pdfbox to v1.1.108 ([932ec54](https://github.com/knowledgepixels/nanodash/commit/932ec5498badc31fc6a6d8545422617c389e80aa))
* **core-deps:** update dependency org.json:json to v20260814 ([13ff09c](https://github.com/knowledgepixels/nanodash/commit/13ff09c3a27a7671d5f250a917a40b21467e6718))
* **core-deps:** update dependency org.nanopub:nanopub to v1.95.1 ([79687de](https://github.com/knowledgepixels/nanodash/commit/79687dea079a2e472df7fe9c96da2d47c1634bcb))
* **core-deps:** update dependency org.slf4j:slf4j-simple to v2.0.20 ([b5513d1](https://github.com/knowledgepixels/nanodash/commit/b5513d1b5bfbffb2fa694c8119a7e55d37cb821b))
* **core-deps:** update dependency org.webjars.npm:trix to v2.1.19 ([81087e9](https://github.com/knowledgepixels/nanodash/commit/81087e9421bb1a760ea9e9d7fd27ac800a9ec054))
* **deps:** update dependency maven to v3.10.0 ([c5b3c58](https://github.com/knowledgepixels/nanodash/commit/c5b3c5845eee97ad84f273d9c178957ccf6d2a4e))
* **deps:** update tomcat docker tag to v11.0.27 ([ea6d973](https://github.com/knowledgepixels/nanodash/commit/ea6d973a2fd818f06e1df8981dc14d6c27fbb564))

### Bug Fixes

* check lookup API without quotation marks in read-only views ([daad0c7](https://github.com/knowledgepixels/nanodash/commit/daad0c74606d1ee48c06af865729c57de5c5b563))
* parse EBI OLS lookups given with the /ols4/ path ([93ba12d](https://github.com/knowledgepixels/nanodash/commit/93ba12d073b2cd2e652d3d5449e7f5cd219c90a3))
* reject non-IRI values in explore page and link builder ([fa64178](https://github.com/knowledgepixels/nanodash/commit/fa641787da3d85471a1db79e2aecd7182b4d3ec3))
* tighten RA hash validation to reject path suffixes ([b7084cb](https://github.com/knowledgepixels/nanodash/commit/b7084cbf2e4c87d931e426f7fe22213421ca177b))
* use absolute path for favicon in HTML templates ([01f519b](https://github.com/knowledgepixels/nanodash/commit/01f519b332bfb8766a45647d7754861481933577))
* **views:** let a network view's nodes be dragged without navigating away ([ea75433](https://github.com/knowledgepixels/nanodash/commit/ea75433e8a80c312e8bf815c34406c65e356bb95)), closes [#823](https://github.com/knowledgepixels/nanodash/issues/823)

### Tests

* **deps:** update dependency org.junit.jupiter:junit-jupiter to v6.1.3 ([42e5555](https://github.com/knowledgepixels/nanodash/commit/42e5555c7bdfbd324902d6e8aa5436d4d5928cd2))
* **deps:** update mockito monorepo to v5.24.0 ([1056cb1](https://github.com/knowledgepixels/nanodash/commit/1056cb1a1978f3f90bc0ee82f12c54d896ab606a))

### Build and continuous integration

* **deps:** update actions/checkout action to v6.1.0 ([cab9e09](https://github.com/knowledgepixels/nanodash/commit/cab9e09da323022bf561d4637041c7276a8f73fb))
* **deps:** update actions/checkout action to v7 ([f22b4ee](https://github.com/knowledgepixels/nanodash/commit/f22b4ee36ad26f795b6d56b6f96bb25a0323161a))
* **deps:** update actions/setup-java action to v6 ([46a5c34](https://github.com/knowledgepixels/nanodash/commit/46a5c3409a6f02174ec06540c51ec8c86a8dd1dc))
* **deps:** update actions/setup-node action to v7 ([ddb4085](https://github.com/knowledgepixels/nanodash/commit/ddb408576a4e0c039f210c3c67d65a5f26068089))
* **deps:** update coverallsapp/github-action action to v2.3.8 ([faf9391](https://github.com/knowledgepixels/nanodash/commit/faf939111d39e8b90e93dfbdf294606e4f5e6657))
* **deps:** update dependency com.google.cloud.tools:jib-maven-plugin to v3.5.2 ([6f8b1e5](https://github.com/knowledgepixels/nanodash/commit/6f8b1e54116f072e908e5670b347905f30dd7cf6))
* **deps:** update dependency org.apache.maven.plugins:maven-compiler-plugin to v3.16.0 ([fa41762](https://github.com/knowledgepixels/nanodash/commit/fa41762b35327f24c1334431a049b3e3d05bb650))
* **deps:** update dependency org.apache.maven.plugins:maven-surefire-plugin to v3.6.1 ([eef6227](https://github.com/knowledgepixels/nanodash/commit/eef622759e54359bcf2276d76834799a42b2b71d))
* **deps:** update dependency org.jacoco:jacoco-maven-plugin to v0.8.16 ([e3c6294](https://github.com/knowledgepixels/nanodash/commit/e3c6294aba0743bdb6b7296c7b418e0d1bfc3e77))
* **renovate:** group Wicket and Wicketstuff updates as core-deps ([6d06596](https://github.com/knowledgepixels/nanodash/commit/6d0659628875484a22218a0892f6bc572b7a3b4c))
* **renovate:** keep wicket-tester as test(deps) with its own version property ([dd71030](https://github.com/knowledgepixels/nanodash/commit/dd710300505eee89e9527aad4220a8541f6cd49a))

### General maintenance

* add .DS_Store to .gitignore ([2be3994](https://github.com/knowledgepixels/nanodash/commit/2be39945ec38c35fcd69617705a34f2b320847bb))
* Optimized Logging ([7937abe](https://github.com/knowledgepixels/nanodash/commit/7937abec2dc5486f608047c2a81006a8aa1f23bb))
* **renovate:** add configuration ([f9e58fe](https://github.com/knowledgepixels/nanodash/commit/f9e58fe618651c465c91816ed6915cf700b561da))
* setting next snapshot version [skip ci] ([ae0e1db](https://github.com/knowledgepixels/nanodash/commit/ae0e1db6c49ab7c9db10e78a7fe30984ff170726))

### Refactoring

* **template:** read the reserved local names from nanopub-java ([293efc1](https://github.com/knowledgepixels/nanodash/commit/293efc1aadf41e0cd25bfc4a049ed15f8044e4eb)), closes [#727](https://github.com/knowledgepixels/nanodash/issues/727)

## [5.21.2](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.21.1...nanodash-5.21.2) (2026-10-25)

### Bug Fixes

* **part-page:** name the context only on a person's part page ([046f3f7](https://github.com/knowledgepixels/nanodash/commit/046f3f7b44f53cc1c7aef6db003c1ca15d70a9f7)), closes [#822](https://github.com/knowledgepixels/nanodash/issues/822)

### General maintenance

* setting next snapshot version [skip ci] ([e6498f7](https://github.com/knowledgepixels/nanodash/commit/e6498f7f550c33da0bdf244fca5854694d7f054d))

## [5.21.1](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.21.0...nanodash-5.21.1) (2026-10-24)

### Bug Fixes

* **explore:** don't fail a nanopub whose pubinfo template can't be loaded ([bfd335e](https://github.com/knowledgepixels/nanodash/commit/bfd335eb9ca784b9c439f9299431b32c95bffa72))

### General maintenance

* setting next snapshot version [skip ci] ([ebd2ab9](https://github.com/knowledgepixels/nanodash/commit/ebd2ab96d008a5fbe3de8834e004b22cc6b40724))

## [5.21.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.20.0...nanodash-5.21.0) (2026-10-23)

### Features

* **links:** take a person to their page inside the space they are met in ([18edb47](https://github.com/knowledgepixels/nanodash/commit/18edb47a24a8589e30efa691a095511d722d4cc1)), closes [#822](https://github.com/knowledgepixels/nanodash/issues/822)
* **part-page:** give a person's part page the same face as their own page ([a2a158e](https://github.com/knowledgepixels/nanodash/commit/a2a158e9caffb5edca3335cedfa47995b273ee4c))
* **part-page:** say in the heading which space the part is shown in ([ef5db35](https://github.com/knowledgepixels/nanodash/commit/ef5db35797dd1c9c6287f92b213deb2600e64ff9))
* **part-page:** show the way to a resource's own page instead of hiding it ([03a9b35](https://github.com/knowledgepixels/nanodash/commit/03a9b350cdd1adae2d0fb063ec9f1325fa489e5c))

### Bug Fixes

* **links:** keep people on their profiles where a space only owns a view they fit ([8a71021](https://github.com/knowledgepixels/nanodash/commit/8a7102103d84a399bf2c1fcace631a2d7d4a76f1))
* **nav:** keep the back-link to a part across a tab switch ([5c71c7b](https://github.com/knowledgepixels/nanodash/commit/5c71c7b5a764fbfeccd9a6de6b0bdf59781b7c31)), closes [#697](https://github.com/knowledgepixels/nanodash/issues/697)
* **nav:** name the context in a back-crumb pointing at a part page ([ac2929d](https://github.com/knowledgepixels/nanodash/commit/ac2929da491391cc84799ccd73f58fee049d4b91))

### Documentation

* version-independent IRI instead of "kind", and the [#787](https://github.com/knowledgepixels/nanodash/issues/787) behaviour ([571239b](https://github.com/knowledgepixels/nanodash/commit/571239bb88f63ad0d32ce114396c5a17861c7f99))

### Performance improvements

* **views:** lay a network out on screen instead of behind a blank box ([a5bb3ba](https://github.com/knowledgepixels/nanodash/commit/a5bb3bae30a02e131ae1e49d53a2f955db2b3f46)), closes [#823](https://github.com/knowledgepixels/nanodash/issues/823)

### General maintenance

* setting next snapshot version [skip ci] ([f312675](https://github.com/knowledgepixels/nanodash/commit/f3126755e2c51200319fc4eba5b7ae1e96fabad9))

## [5.20.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.19.1...nanodash-5.20.0) (2026-10-21)

### Features

* **forms:** add a date placeholder typed by the precision entered ([c4caf69](https://github.com/knowledgepixels/nanodash/commit/c4caf69ba1f70e1d37598f3e85cf583ec76b4e2a)), closes [#726](https://github.com/knowledgepixels/nanodash/issues/726)
* **forms:** list a governed thing with its space and its date ([9850531](https://github.com/knowledgepixels/nanodash/commit/9850531d5db441fe7b394a5e62c8d6e5d84d5638)), closes [#817](https://github.com/knowledgepixels/nanodash/issues/817)
* **forms:** list the values on offer newest first ([49cadec](https://github.com/knowledgepixels/nanodash/commit/49cadec124c439134ccf96663ea71b519a6e820c))
* **forms:** make the timezone dropdown searchable ([cfa4de1](https://github.com/knowledgepixels/nanodash/commit/cfa4de1ae8f89d938d9cb52959c37ca43abb1c33)), closes [#266](https://github.com/knowledgepixels/nanodash/issues/266)
* **forms:** note where a value the template names comes from ([8d15fce](https://github.com/knowledgepixels/nanodash/commit/8d15fce92f78905bf2256838f36dac2f5ec6ab0d))
* **forms:** say under a guided choice whether its lookup APIs are reachable ([b5bd325](https://github.com/knowledgepixels/nanodash/commit/b5bd325b13f08da93977c6f5d73834239804c89f)), closes [#763](https://github.com/knowledgepixels/nanodash/issues/763)
* **forms:** shorten the artifact code in the URLs on offer ([4fd390d](https://github.com/knowledgepixels/nanodash/commit/4fd390d2c9e7ac04a019be540e918fa5851a32f3))
* **forms:** show who a found thing comes from, newest first ([890b7c6](https://github.com/knowledgepixels/nanodash/commit/890b7c66cfb67d2ee1183a712fb5c0c1f41aeac5)), closes [#765](https://github.com/knowledgepixels/nanodash/issues/765)
* **forms:** tidy up the dropdown entries ([5531588](https://github.com/knowledgepixels/nanodash/commit/553158898aeba8a921c834cd950b37668975faac))
* **lookup:** run the newest-first find-things query ([84299e1](https://github.com/knowledgepixels/nanodash/commit/84299e132aac63af3bb1ecaca49e354daa44c16e)), closes [#796](https://github.com/knowledgepixels/nanodash/issues/796)
* **seo:** make Nanodash findable by search engines ([ceb010b](https://github.com/knowledgepixels/nanodash/commit/ceb010b5dc1c7f74852b5d5ebfd8bd7ffb0715ef)), closes [#704](https://github.com/knowledgepixels/nanodash/issues/704) [#710](https://github.com/knowledgepixels/nanodash/issues/710) [#168](https://github.com/knowledgepixels/nanodash/issues/168) [#804](https://github.com/knowledgepixels/nanodash/issues/804) [#168](https://github.com/knowledgepixels/nanodash/issues/168)
* **templates:** describe how to fill in each statement ([04b606e](https://github.com/knowledgepixels/nanodash/commit/04b606e0c60660cdb8f76062808bede22cd613ac)), closes [#45](https://github.com/knowledgepixels/nanodash/issues/45)
* **templates:** report introduced resources with a fixed foreign IRI ([057735b](https://github.com/knowledgepixels/nanodash/commit/057735b068b346a9701ac5449983532308bf2e68)), closes [#749](https://github.com/knowledgepixels/nanodash/issues/749)
* **templates:** say whether the API a template gives can be reached ([6ca81ba](https://github.com/knowledgepixels/nanodash/commit/6ca81ba92f93be41b5a72cc8f25039948e00b940)), closes [#763](https://github.com/knowledgepixels/nanodash/issues/763)
* **views:** draw a view's result as an interactive network ([7b6f564](https://github.com/knowledgepixels/nanodash/commit/7b6f5649cc29d65000390cdc155e6907faf8e81c)), closes [#792](https://github.com/knowledgepixels/nanodash/issues/792)
* **views:** name a network edge's relation, and describe its nodes on hover ([ba1eead](https://github.com/knowledgepixels/nanodash/commit/ba1eead1af31a2a5bea49cc0be77f988d0e34c94)), closes [#792](https://github.com/knowledgepixels/nanodash/issues/792)
* **views:** read a network's IRIs from a status line, its words from the hover box ([81a1ea6](https://github.com/knowledgepixels/nanodash/commit/81a1ea6fd2996ce5807466ac17c619884b6d3db6))

### Bug Fixes

* **explore:** show what is known about a term instead of four empty boxes ([3fc452a](https://github.com/knowledgepixels/nanodash/commit/3fc452aaf51b6573c14bc8fc350cf95fa57bedf3))
* **forms:** ask for the browser's timezone only where a time can be entered ([4459eac](https://github.com/knowledgepixels/nanodash/commit/4459eac345d8da7e713d9600eb12c7e03bea5dcc))
* **forms:** ask for the parts the coarsest accepted precision needs upfront ([0604b8f](https://github.com/knowledgepixels/nanodash/commit/0604b8fed6f097de725b14c66edc4f4be95e3872))
* **forms:** keep a lazily checked API status on its line under the field ([542fd2c](https://github.com/knowledgepixels/nanodash/commit/542fd2c856fc841d04715803163f124fb10d45d5)), closes [#763](https://github.com/knowledgepixels/nanodash/issues/763)
* **forms:** keep newlines in literals of value placeholder fields ([7297a3c](https://github.com/knowledgepixels/nanodash/commit/7297a3cf9538ded8abbfac705c5428b3ac5801e7)), closes [#103](https://github.com/knowledgepixels/nanodash/issues/103)
* **forms:** line the API status up with the start of its field ([486dcb5](https://github.com/knowledgepixels/nanodash/commit/486dcb5669ec7bdb498a8b318d6fda075e215d7e)), closes [#763](https://github.com/knowledgepixels/nanodash/issues/763)
* **forms:** offer every part of a date placeholder from the start ([862e2f3](https://github.com/knowledgepixels/nanodash/commit/862e2f37d8c1489df26cce0243cd3992bdf1c865))
* **forms:** offer only the days the month picked has ([cd82e2e](https://github.com/knowledgepixels/nanodash/commit/cd82e2ea14ffbc590a7fed3c1f3052b98a7200eb))
* **forms:** prompt for a search term when opening a lookup-only guided choice ([7fd06ec](https://github.com/knowledgepixels/nanodash/commit/7fd06ec6e19923ea7282745f460c47fbccbeb07f))
* **forms:** report only lookup APIs that cannot be reached ([5c23c81](https://github.com/knowledgepixels/nanodash/commit/5c23c817f4eb0bf2fa62808efa7afa86ee3b5143)), closes [#815](https://github.com/knowledgepixels/nanodash/issues/815)
* **forms:** say "No results found" above the entry that mints a new term ([254a1a3](https://github.com/knowledgepixels/nanodash/commit/254a1a3296085310cb3caa1c2348f9883f79ca50))
* **forms:** show a locked field's URI in a hover box ([15b21d1](https://github.com/knowledgepixels/nanodash/commit/15b21d175c4e2497591b32514bb0325746faab8a)), closes [#786](https://github.com/knowledgepixels/nanodash/issues/786)
* **forms:** show the text of an HTML description in guided choices ([883d97f](https://github.com/knowledgepixels/nanodash/commit/883d97f4897f62a803460eb7140082402b63f373))
* **lookup:** don't log an error for an OLS term without a description ([b6d32cb](https://github.com/knowledgepixels/nanodash/commit/b6d32cb8ee6084cfb57401a75e734128c64bcda8))
* **lookup:** send the search term once to nanopub queries, and treat HTTP errors as outages ([50ea16f](https://github.com/knowledgepixels/nanodash/commit/50ea16f096f1e9cbe1a8864c4963923fecbbfd0a))
* **lookup:** skip a blank search term for nanopub queries too ([97515fd](https://github.com/knowledgepixels/nanodash/commit/97515fd54414fe6a8668f764b0143d95e1544b88))
* **lookup:** skip blank terms for HTTP APIs and log their outages as warnings ([3238b04](https://github.com/knowledgepixels/nanodash/commit/3238b04943dbb4177a1618313d68523f826d6f21))
* **privacy:** name protected nanopubs only where they are possible ([3dac9ec](https://github.com/knowledgepixels/nanodash/commit/3dac9ec241aecee7e765529ce1e02f9eac9524a4))
* **templates:** keep links in a statement description on the text line ([eeb9921](https://github.com/knowledgepixels/nanodash/commit/eeb9921f72089c2dc041e58ebdaf92fef70d32a5))
* **templates:** keep the IRI an auto-escape placeholder was filled from ([d2aaf7e](https://github.com/knowledgepixels/nanodash/commit/d2aaf7ef679d8be435cf507549583bb46bbe58b7))
* **test:** keep the test suite off the production nanopub services ([5044a07](https://github.com/knowledgepixels/nanodash/commit/5044a07699c08b84613b2fdec771624f4a09afa4)), closes [#809](https://github.com/knowledgepixels/nanodash/issues/809)
* **test:** read preferences from a temp directory, not the developer's home ([1e507f3](https://github.com/knowledgepixels/nanodash/commit/1e507f38cd52c748558f5190a652f2f60c2baa57)), closes [#808](https://github.com/knowledgepixels/nanodash/issues/808) [#812](https://github.com/knowledgepixels/nanodash/issues/812) [#813](https://github.com/knowledgepixels/nanodash/issues/813)
* **test:** stop the metadata tests reading the ambient configuration ([a903534](https://github.com/knowledgepixels/nanodash/commit/a9035340279096328d738b855d537b65f8347f28)), closes [#808](https://github.com/knowledgepixels/nanodash/issues/808) [#804](https://github.com/knowledgepixels/nanodash/issues/804)
* **ui:** wrap long URI links and crop their labels ([935edaa](https://github.com/knowledgepixels/nanodash/commit/935edaa9a220357a112d1f95ccd5a0c61cb38ed2))

### Documentation

* note that a "now" default for date placeholders is not planned ([3dcf210](https://github.com/knowledgepixels/nanodash/commit/3dcf2102d089b25e81ce94498d18abbb82c9dad5))
* **notes:** say how the test suite is kept off the public services ([ea00962](https://github.com/knowledgepixels/nanodash/commit/ea009621ce9169ea7fff0b714ec2f0f32b582831)), closes [#809](https://github.com/knowledgepixels/nanodash/issues/809)
* point the date placeholder's open ends to their own issues ([d0888f7](https://github.com/knowledgepixels/nanodash/commit/d0888f7980e66d5567344b875e9d2a011ed8321b)), closes [#444](https://github.com/knowledgepixels/nanodash/issues/444) [#799](https://github.com/knowledgepixels/nanodash/issues/799) [#800](https://github.com/knowledgepixels/nanodash/issues/800) [#444](https://github.com/knowledgepixels/nanodash/issues/444)

### Performance improvements

* **views:** stop loading vis-network's 220 KB stylesheet for one rule ([778974a](https://github.com/knowledgepixels/nanodash/commit/778974a471c826e11fa2b71beb2ac108d4945d5a))

### Tests

* **cache:** stop waiting on the shared pool after each persistence test ([59b14f1](https://github.com/knowledgepixels/nanodash/commit/59b14f19cbe47de5fea5fd62cb310498969bff2d)), closes [#805](https://github.com/knowledgepixels/nanodash/issues/805)
* **threadpool:** wait on a pool of the test's own, not on the shared one ([cfee9ea](https://github.com/knowledgepixels/nanodash/commit/cfee9ea57ce0de4e23fee5b3568669700165811d))

### Build and continuous integration

* one test run per ref, one release at a time ([e213222](https://github.com/knowledgepixels/nanodash/commit/e21322218568070c1626ef46782ae1cc800196a8)), closes [#809](https://github.com/knowledgepixels/nanodash/issues/809) [#809](https://github.com/knowledgepixels/nanodash/issues/809)
* **test:** run the tests in four JVMs ([edccf6f](https://github.com/knowledgepixels/nanodash/commit/edccf6fc50424fea2ae97ec9d80d2369c7042184))

### General maintenance

* setting next snapshot version [skip ci] ([efa164d](https://github.com/knowledgepixels/nanodash/commit/efa164d5b3f370ccedeaad87fa9ac87bc74d02d6))

### Refactoring

* **forms:** share the timezone choice and time picker of date and time fields ([2993d2a](https://github.com/knowledgepixels/nanodash/commit/2993d2a5abdb99211d931031f2882d9dc9e36367))
* **lookup:** move the parsers into a lookup.parser subpackage ([050024b](https://github.com/knowledgepixels/nanodash/commit/050024beb0b439710652165dfdf1b630c7213612))
* **lookup:** one parser per lookup API, registered by URL ([822141f](https://github.com/knowledgepixels/nanodash/commit/822141ff413ed12421c9d5ba8b558e3ed47f9641)), closes [#151](https://github.com/knowledgepixels/nanodash/issues/151)

## [5.19.1](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.19.0...nanodash-5.19.1) (2026-10-16)

### Bug Fixes

* **privacy:** only bind the footer on pages whose markup has one ([169ff7f](https://github.com/knowledgepixels/nanodash/commit/169ff7f9c5e8a876b99d215efa0af9d9c52d0a81))

### General maintenance

* setting next snapshot version [skip ci] ([087faed](https://github.com/knowledgepixels/nanodash/commit/087faed58fda0b7b31b2b86896ba10f163c85417))

## [5.19.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.18.0...nanodash-5.19.0) (2026-10-15)

### Features

* **privacy:** add a privacy page linked from every page ([2af808e](https://github.com/knowledgepixels/nanodash/commit/2af808e3271d9a5d8679d51fc096248d4d6024da)), closes [#692](https://github.com/knowledgepixels/nanodash/issues/692)
* **publish:** retire the publish confirmation on a visible countdown ([0e1bbb5](https://github.com/knowledgepixels/nanodash/commit/0e1bbb5b6a03b2c3ddf1e3ff9472cc1b9629a5ea)), closes [#777](https://github.com/knowledgepixels/nanodash/issues/777)

### Bug Fixes

* **explore:** take a nanopublication sub-IRI to its page under the space ([2b46867](https://github.com/knowledgepixels/nanodash/commit/2b46867909aa1b2edf4e10029f635989246c11d6)), closes [#284](https://github.com/knowledgepixels/nanodash/issues/284) [#623](https://github.com/knowledgepixels/nanodash/issues/623) [#780](https://github.com/knowledgepixels/nanodash/issues/780)
* **ui:** keep hover boxes from widening the page ([c493256](https://github.com/knowledgepixels/nanodash/commit/c49325671e9dd143db1983e6acea7ae235b6d87b)), closes [#783](https://github.com/knowledgepixels/nanodash/issues/783)

### Tests

* **views:** pin a multi-parameter publish link through the sanitizer ([aa8ec1c](https://github.com/knowledgepixels/nanodash/commit/aa8ec1cf923f01c9c0d239726fecede8b8b068f0))

### General maintenance

* setting next snapshot version [skip ci] ([dac8579](https://github.com/knowledgepixels/nanodash/commit/dac8579391c1a0dd8f667e8f59718499b0f53912))

## [5.18.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.17.1...nanodash-5.18.0) (2026-10-12)

### Features

* **publish:** log which arrival milestone a post-publish refresh waits for ([3133364](https://github.com/knowledgepixels/nanodash/commit/31333641b17e5b9f5de817681a704ba3344bf2b7))
* **svg:** offer a full-size toggle for a figure the panel has shrunk ([feb896e](https://github.com/knowledgepixels/nanodash/commit/feb896e844b290e88ac6334234bb68e37f7479bb))

### Bug Fixes

* **publish:** wait for a role grant to take effect before settling the view ([a5fa1ff](https://github.com/knowledgepixels/nanodash/commit/a5fa1ff5a1cb14d5b79bf913506ca8e45e974845)), closes [#629](https://github.com/knowledgepixels/nanodash/issues/629)
* **space:** follow a space's owl:sameAs alias, answer an unknown id plainly ([eb55aaa](https://github.com/knowledgepixels/nanodash/commit/eb55aaaab0b0626f02a162f09e4af56c986b26af))

### General maintenance

* setting next snapshot version [skip ci] ([ff53cea](https://github.com/knowledgepixels/nanodash/commit/ff53cea141649c0bf6e73178802ec99b798ba8d4))

## [5.17.1](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.17.0...nanodash-5.17.1) (2026-10-09)

### Bug Fixes

* **explore:** make RdfSource serializable and answer a missing id plainly ([19b1937](https://github.com/knowledgepixels/nanodash/commit/19b19372411087cb0b9fe77bb009d7bf55c4956f)), closes [#710](https://github.com/knowledgepixels/nanodash/issues/710)

### General maintenance

* setting next snapshot version [skip ci] ([b09ff5c](https://github.com/knowledgepixels/nanodash/commit/b09ff5cbc2e60518bc9f4163ed0be731feee26da))

## [5.17.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.16.0...nanodash-5.17.0) (2026-10-09)

### Features

* **dropdowns:** look up dropdown APIs in parallel and cache the results ([8e1cf8c](https://github.com/knowledgepixels/nanodash/commit/8e1cf8c7e958ec8e5ff7d8f62a5025da85331c3e)), closes [#88](https://github.com/knowledgepixels/nanodash/issues/88)
* **dropdowns:** search 250 ms after typing instead of 500 ms ([b9f71d4](https://github.com/knowledgepixels/nanodash/commit/b9f71d47ccc1406bac3bc58f06bf0062f2dd07a1)), closes [#88](https://github.com/knowledgepixels/nanodash/issues/88)
* **explore:** describe nanopublication pages to search engines ([51fd96d](https://github.com/knowledgepixels/nanodash/commit/51fd96df5cc4c4e39db75dfab04d1390b5fb4d3c)), closes [#710](https://github.com/knowledgepixels/nanodash/issues/710) [#168](https://github.com/knowledgepixels/nanodash/issues/168)
* **forms:** check typed literals in the form field instead of only at signing ([a8b958f](https://github.com/knowledgepixels/nanodash/commit/a8b958fb0f7b739fce0b8064bd654cfe5a381a8c)), closes [#751](https://github.com/knowledgepixels/nanodash/issues/751)
* **forms:** clear a filled-in optional statement with one click ([b63cbb0](https://github.com/knowledgepixels/nanodash/commit/b63cbb051fdb7edc08cad52863b1f0a86d85d5d7)), closes [#145](https://github.com/knowledgepixels/nanodash/issues/145)
* **forms:** highlight an invalid literal field while typing ([f930bb3](https://github.com/knowledgepixels/nanodash/commit/f930bb3f0b1c00bf441f9911c0f61ff05fd1eafb))
* **forms:** name the field in its error messages ([565b27a](https://github.com/knowledgepixels/nanodash/commit/565b27a4ee79e85a0028fdbb6f7fa5956f90536c))
* group rows of a result table under header rows via a "_group" column ([d7a5498](https://github.com/knowledgepixels/nanodash/commit/d7a54987b042519dc4f8a71e247d7d13046aa604))
* **part-page:** offer the part's own page in the title menu ([3b5671c](https://github.com/knowledgepixels/nanodash/commit/3b5671c97322b8b43ad3cce8c6e42ddbf1629f7c)), closes [#697](https://github.com/knowledgepixels/nanodash/issues/697)
* **QueryResultThread:** add component for displaying a thread view and helpers ([5a8763c](https://github.com/knowledgepixels/nanodash/commit/5a8763ca1ed0585093ccfef4f06980cd7ae4de68))
* sort within groups when a result has a "_group" column ([62f065e](https://github.com/knowledgepixels/nanodash/commit/62f065e74f2ff0a3f3bf65f329c813d6d53e88ad))
* **ThreadNodePanel:** add component for displaying a node in a thread ([4ed9f9b](https://github.com/knowledgepixels/nanodash/commit/4ed9f9bac27a600925e94a7b0d02a6412e60d017))

### Bug Fixes

* fall back to dct:title for a part page's title ([cc9d706](https://github.com/knowledgepixels/nanodash/commit/cc9d70622702ec3e1e9a240ae5dec8b9b8b3d732))
* **part-page:** type an agent part as gen:IndividualAgent ([37c2acf](https://github.com/knowledgepixels/nanodash/commit/37c2acf415bdd3a7e472992d4fc555d4fbcafd13))
* take maintained-resource labels from the resource, not its declaring nanopub ([f074497](https://github.com/knowledgepixels/nanodash/commit/f07449711f523ac221e13cf95a199bc3259d73de))

### Tests

* **DiscussionThread, ThreadNodePanel:** add tests for Thread View related components ([de6a35a](https://github.com/knowledgepixels/nanodash/commit/de6a35a2eb83908e2c5f360c80e77d5c96f77e6e))

### General maintenance

* **kpxl_terms:** add `ThreadView` term for displaying a thread ([8ab7457](https://github.com/knowledgepixels/nanodash/commit/8ab7457d69b59454963c259e03eb184b64207e1a))
* **lookup:** join search terms with String.join instead of JCommander ([228c25f](https://github.com/knowledgepixels/nanodash/commit/228c25fcb158dfb5804de8ef2c370ab8a4f66c8a)), closes [Nanopublication/nanopub-java#111](https://github.com/Nanopublication/nanopub-java/issues/111)
* **QueryResultComponentFactory:** add support for `QueryResultThread` component ([9c9cc87](https://github.com/knowledgepixels/nanodash/commit/9c9cc874a5bbc6859b7a4ab7b5d9e2846164d44f))
* **QueryResultThread:** add builder class ([6a68ad5](https://github.com/knowledgepixels/nanodash/commit/6a68ad53331b3f549f3bd0527044d8ec84ce6b1a))
* setting next snapshot version [skip ci] ([2553e9b](https://github.com/knowledgepixels/nanodash/commit/2553e9b9c0b4bfd6f7dee999ebc78f3378d4878a))
* **style:** update style for Thread view and Node panel ([23cfe50](https://github.com/knowledgepixels/nanodash/commit/23cfe500e05b4b5c3c6e23c12082543727a06ef8))
* update minor code issues after merge conflicts ([0c38442](https://github.com/knowledgepixels/nanodash/commit/0c384421c2b466e048b2bdfa2a6bd938e0308784))
* update ViewActionMappings and DocumentModelBuilder for ThreadView support ([d58ff3e](https://github.com/knowledgepixels/nanodash/commit/d58ff3e4f8b5d75dad74ae3876926177663091df))
* **View:** add ThreadView to supported types ([48c5dd7](https://github.com/knowledgepixels/nanodash/commit/48c5dd78603c8f8897f9e66f9bd06a438be2cb44))

## [5.16.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.15.0...nanodash-5.16.0) (2026-09-25)

### Features

* **html literals:** name the datatype where it says something ([976c392](https://github.com/knowledgepixels/nanodash/commit/976c392f2351a0be728eefe3788f4d13c56fd6fd))
* implement handling and rendering for literals with HTML datatype ([1eaad4c](https://github.com/knowledgepixels/nanodash/commit/1eaad4cafb64b73276c96c951f3c272d2436b2b0))
* **pages:** serve resource pages as RDF by content negotiation and embedded JSON-LD ([6afa221](https://github.com/knowledgepixels/nanodash/commit/6afa221974a807b0c07f946921e7567efc0d10b8)), closes [#710](https://github.com/knowledgepixels/nanodash/issues/710)
* **part-page:** show a part's ancestors in the breadcrumb ([37d3132](https://github.com/knowledgepixels/nanodash/commit/37d31329a20e1738bb163548a97de493c1b71cd4)), closes [#718](https://github.com/knowledgepixels/nanodash/issues/718)
* **publish-form:** name a datatype by its prefix, rdf: as well as xsd: ([25fc2bd](https://github.com/knowledgepixels/nanodash/commit/25fc2bd1e165b32c586a3d00310b2a7f3ed8b417))
* **publish-form:** rich-text editor for rdf:HTML literals ([ca52d19](https://github.com/knowledgepixels/nanodash/commit/ca52d193a6667efc7b1f519458f0b0d3a9539d56))
* **publish:** check whether a minted ID has already been used ([f13d4dd](https://github.com/knowledgepixels/nanodash/commit/f13d4dd7a5437cad3265f5a3cfb23080751af0d9)), closes [#646](https://github.com/knowledgepixels/nanodash/issues/646)
* **site:** single-space site mode (issue [#692](https://github.com/knowledgepixels/nanodash/issues/692), stage A) ([865697a](https://github.com/knowledgepixels/nanodash/commit/865697a7bd65bbd277bdff2501614a61face1e3a))
* **spaces:** list maintained resources pending approval on the About tab ([6dc6ca1](https://github.com/knowledgepixels/nanodash/commit/6dc6ca12b635f4f78a7c5e6d48fd44d39b3f1c8d))
* **spaces:** offer the role beside the warning, above the views it is about ([f431824](https://github.com/knowledgepixels/nanodash/commit/f4318249261003a152296d9c433e2d92e5d9acde))
* **spaces:** say when a view waits on a role the space hasn't attached ([7f8bee5](https://github.com/knowledgepixels/nanodash/commit/7f8bee5c143da9d6183e3a09f189e9fe993af823))
* **views:** render SVG views from CONSTRUCT queries in OntoSVG ([4328f50](https://github.com/knowledgepixels/nanodash/commit/4328f509e1eef8e3e8c242fe573b3af7f536b5a5)), closes [#592](https://github.com/knowledgepixels/nanodash/issues/592)
* **views:** show a view's description below its title ([7990ced](https://github.com/knowledgepixels/nanodash/commit/7990ceda4c773ea7827c8354ed5cb9d67f9fb0a8)), closes [#735](https://github.com/knowledgepixels/nanodash/issues/735)

### Bug Fixes

* **governance:** let an unregistered governedBy fall back to supersedes ([bf4b3c3](https://github.com/knowledgepixels/nanodash/commit/bf4b3c3304cbe6a62c2256641ceb0791487bd063))
* **html literals:** clean up what the editor submits, and show it whole ([1b211c5](https://github.com/knowledgepixels/nanodash/commit/1b211c5be33e43bc11a95b2f8163f26a6c60294e))
* **literals:** cut off only what doesn't fit, not what is long ([45168a7](https://github.com/knowledgepixels/nanodash/commit/45168a7c058bde96ea2fc0da8a1914eda73632fe))
* never fail the start page over a query answer that came back short ([a32ae70](https://github.com/knowledgepixels/nanodash/commit/a32ae70851a3a7668e9cdc556830f3aba0588654))
* **pages:** escape head tag attributes and show descriptions as text ([3797bec](https://github.com/knowledgepixels/nanodash/commit/3797bec9149375295a858ef947ebd576d772e378))
* **part-page:** follow the declared hierarchy, not the reader's path ([a0ac17c](https://github.com/knowledgepixels/nanodash/commit/a0ac17c474674e9a236d9c104d683f41f88d825b)), closes [#697](https://github.com/knowledgepixels/nanodash/issues/697)
* **preview:** no template form for a nanopublication without a template ([2410443](https://github.com/knowledgepixels/nanodash/commit/2410443fd64bf101db537d4296ac662b079dfa91)), closes [#597](https://github.com/knowledgepixels/nanodash/issues/597)
* **publish-form:** let parameters override the nanopublication filled in ([cc677cc](https://github.com/knowledgepixels/nanodash/commit/cc677cc50142d51afbc848294a1b5e77f83ee45c)), closes [#73](https://github.com/knowledgepixels/nanodash/issues/73)
* **publish-form:** use Trix for rdf:HTML literals, not the Kendo editor ([6ae33d5](https://github.com/knowledgepixels/nanodash/commit/6ae33d586057ac4326c21f419bf4e502e16ee14a)), closes [#678](https://github.com/knowledgepixels/nanodash/issues/678)
* **publish:** exempt the identifier a source carries, not the fill mode ([d0c8516](https://github.com/knowledgepixels/nanodash/commit/d0c8516cf24f04a4ef3f10a8d20bc8cd41f6dcf7)), closes [#646](https://github.com/knowledgepixels/nanodash/issues/646)
* **publish:** refuse a name the nanopublication keeps for itself ([fd58069](https://github.com/knowledgepixels/nanodash/commit/fd58069dbe8d6478ec6e472a7bdda51a8dc22d33))
* **script:** render date-only values as calendar days, not UTC instants ([a2b833b](https://github.com/knowledgepixels/nanodash/commit/a2b833b1b0e0b9659e1d323d993845dc257b40db))
* **site:** give a foreign term a page instead of sending it away ([1c3f17e](https://github.com/knowledgepixels/nanodash/commit/1c3f17e204ed5ab09a77001c276ea4b41df4175c)), closes [#692](https://github.com/knowledgepixels/nanodash/issues/692)
* **site:** hide a breadcrumb of a single crumb ([0e66de0](https://github.com/knowledgepixels/nanodash/commit/0e66de08396edc6a57b5a47a7f1e74e7cd0d50cc)), closes [#692](https://github.com/knowledgepixels/nanodash/issues/692)
* **views:** keep title-less paragraph menus aligned at the right edge ([2241b24](https://github.com/knowledgepixels/nanodash/commit/2241b24de061d245770d707b57a8d004177e5bfe))
* **views:** let a view's description carry markup ([74cf965](https://github.com/knowledgepixels/nanodash/commit/74cf9650ffacfe221be988c908fda0aef6ef5a35)), closes [#735](https://github.com/knowledgepixels/nanodash/issues/735)
* **views:** offer "deactivate view display" for preset-supplied views ([25a6ef8](https://github.com/knowledgepixels/nanodash/commit/25a6ef85aaadfc9f3fac63a87092af0b94755f07))
* **views:** point the About-tab Info view constants at views, not kinds ([a3eb229](https://github.com/knowledgepixels/nanodash/commit/a3eb2291dac30c305efd963996b370ab0693beec))

### Documentation

* **site:** describe Stage B as one host name per site ([e6401ca](https://github.com/knowledgepixels/nanodash/commit/e6401ca5f57f9a643596d99c89d12b1f991f3367))

### Performance improvements

* **views:** point view-display lookups at faster query versions ([9c6ba7b](https://github.com/knowledgepixels/nanodash/commit/9c6ba7bd41c1dddcd42052a2c4150ab1eb0707bd))

### Tests

* **template:** skip the lookup-API test when the service answers nothing ([5c6388e](https://github.com/knowledgepixels/nanodash/commit/5c6388ec1f371720b411acab4a5fe68195210ee5))

### General maintenance

* **queries:** update pinned query IDs to their latest versions ([29fa1b5](https://github.com/knowledgepixels/nanodash/commit/29fa1b5beba7a4bcaf8edf9453eccead2768a456))
* setting next snapshot version [skip ci] ([3d19009](https://github.com/knowledgepixels/nanodash/commit/3d19009f13eeccde53fde6e830842036dbaebdd7))
* **template:** use the ntemplate terms nanopub-java already declares ([8a28a09](https://github.com/knowledgepixels/nanodash/commit/8a28a094182b71de411299422d47d088d4f212a9)), closes [Nanopublication/nanopub-java#156](https://github.com/Nanopublication/nanopub-java/issues/156)

### Style improvements

* **publish-form:** end the statement at the foot of the HTML editor ([ea73422](https://github.com/knowledgepixels/nanodash/commit/ea7342283bf471ac15384da187388f4e62aa905e))
* **publish-form:** let the HTML editor use the rest of the line ([47bef4b](https://github.com/knowledgepixels/nanodash/commit/47bef4b55706f8db23b559832c25a37b444ae315))

### Refactoring

* **publish:** gate the existing-ID check on nt:NewUriPlaceholder ([2d2013d](https://github.com/knowledgepixels/nanodash/commit/2d2013d01b0d26faa8331b228f7af7c49111525b)), closes [#669](https://github.com/knowledgepixels/nanodash/issues/669)
* **queries:** drop unused query constants ([888938d](https://github.com/knowledgepixels/nanodash/commit/888938dea9ecdc7549280e321b9ac8aa8f2cfda5))
* retire the legacy project pages ([d7e275d](https://github.com/knowledgepixels/nanodash/commit/d7e275d56b83e81db8a3bb9fa8a326bde7ee5707))
* **spaces:** fold not-yet-listed kinds into the About tab's maintained resources ([3497b5c](https://github.com/knowledgepixels/nanodash/commit/3497b5c69559bb99b1872eb9e7a8436ecca587e3))
* **spaces:** name the About-tab list in terms of listing as maintained resources ([049eee6](https://github.com/knowledgepixels/nanodash/commit/049eee62d6b4ed863d61eec9de1197390bd3965a))
* take the resource as a model in the components that outlive a request ([e5f40ff](https://github.com/knowledgepixels/nanodash/commit/e5f40ff7c26357cc401ad31622b01a06f92eef54)), closes [#459](https://github.com/knowledgepixels/nanodash/issues/459)
* **UtilsTest:** update after merge ([5f95269](https://github.com/knowledgepixels/nanodash/commit/5f95269f1c25c5c303005d120c1b78bde19a5744))
* **views:** rename and reorder view-display source links ([9dd4454](https://github.com/knowledgepixels/nanodash/commit/9dd445409ce5ea6b5d4b7544f2263fee9b262ba4))

## [5.15.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.14.0...nanodash-5.15.0) (2026-09-11)

### Features

* **pages:** describe pages to search engines and link previews ([3f257e2](https://github.com/knowledgepixels/nanodash/commit/3f257e26edded6cb8d65b34fb658a06febe0c4cb)), closes [#704](https://github.com/knowledgepixels/nanodash/issues/704)
* **presets:** key preset assignments on the preset kind and offer an update action ([a64e46d](https://github.com/knowledgepixels/nanodash/commit/a64e46d9f8ab29a3c5ca0d4db67287f91bd83d48)), closes [#607](https://github.com/knowledgepixels/nanodash/issues/607)
* **spaces:** show member names instead of bare ORCIDs in space user listings ([c43c019](https://github.com/knowledgepixels/nanodash/commit/c43c0191a4849a01ba2c55dc78df8d351359faf8))
* **views:** let a paragraph link to its own part page ([776513a](https://github.com/knowledgepixels/nanodash/commit/776513a9b14de1ac6ee1b74030d5b27c37685bc0)), closes [#701](https://github.com/knowledgepixels/nanodash/issues/701) [#697](https://github.com/knowledgepixels/nanodash/issues/697) [#701](https://github.com/knowledgepixels/nanodash/issues/701)
* **views:** let a view decide what its actions act on ([3299e51](https://github.com/knowledgepixels/nanodash/commit/3299e5102713a2bb5f67e54636184c6a8228801d))

### Bug Fixes

* **cache:** let closing the entry store stop the writers in it ([da0b5de](https://github.com/knowledgepixels/nanodash/commit/da0b5dee5d725c6e7a083780238cfbd2d5c949b3)), closes [#668](https://github.com/knowledgepixels/nanodash/issues/668)
* **navigation:** carry the resource part across links out of a part page ([40e9258](https://github.com/knowledgepixels/nanodash/commit/40e9258e024bc86ad55bf1001adf688d9090ef80)), closes [#697](https://github.com/knowledgepixels/nanodash/issues/697)
* read role schema:name in both schema.org schemes in role listings ([67c5390](https://github.com/knowledgepixels/nanodash/commit/67c539052dc90cc677b457c75ab1d27fe447bb4d))
* **views:** even out the spacing around paragraph headings ([912e9ca](https://github.com/knowledgepixels/nanodash/commit/912e9cada04fb5ad252f3a035e5fe5615adb3f8a))

### General maintenance

* setting next snapshot version [skip ci] ([e8ddcae](https://github.com/knowledgepixels/nanodash/commit/e8ddcae57907fac7f77374288eccd96607ac5905))

### Style improvements

* **views:** use the bare recycling glyph for the override action icon ([4de08d5](https://github.com/knowledgepixels/nanodash/commit/4de08d52e972ac4abab2a5b4b98972d2e609051b))

## [5.14.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.13.0...nanodash-5.14.0) (2026-09-08)

### Features

* **protected nanopubs:** flag them, and say when the services are restricted ([1fd9b94](https://github.com/knowledgepixels/nanodash/commit/1fd9b94d81a798d7bf025bda18ed7845787bd772)), closes [#671](https://github.com/knowledgepixels/nanodash/issues/671)
* **publish:** let users of local instances publish protected nanopublications ([5195919](https://github.com/knowledgepixels/nanodash/commit/51959190b57f7f7e43ce76dce9cf43023b34d9c9)), closes [#671](https://github.com/knowledgepixels/nanodash/issues/671)
* **template:** start an empty year field's spinner at the current year ([27b33d6](https://github.com/knowledgepixels/nanodash/commit/27b33d6d0d37926d30d9dd32c481a32558fd1bcb))
* **template:** support xsd:gYear and its relatives as placeholder types ([dc0a3a8](https://github.com/knowledgepixels/nanodash/commit/dc0a3a8b3312b4afffdce657345f007a9d12632d)), closes [#670](https://github.com/knowledgepixels/nanodash/issues/670)
* **title bar:** say when a service cannot answer, instead of failing part by part ([c1b0b1b](https://github.com/knowledgepixels/nanodash/commit/c1b0b1b0648e3ef7da9c216fa57f27a6aac8b460)), closes [#600](https://github.com/knowledgepixels/nanodash/issues/600) [#681](https://github.com/knowledgepixels/nanodash/issues/681)
* **views:** pre-fill a result action's form from a fill query ([#690](https://github.com/knowledgepixels/nanodash/issues/690)) ([dcc1f69](https://github.com/knowledgepixels/nanodash/commit/dcc1f698da51224620e26d4a7c5f4a99760343f1))

### Bug Fixes

* **cold start:** serve pages when a service cannot answer ([667d43a](https://github.com/knowledgepixels/nanodash/commit/667d43a0a8e121bffa7375db610bce00a1590357)), closes [#681](https://github.com/knowledgepixels/nanodash/issues/681) [#684](https://github.com/knowledgepixels/nanodash/issues/684)
* **config:** let an explicitly configured main registry/query URL win ([1e198f2](https://github.com/knowledgepixels/nanodash/commit/1e198f2440e340c758e2cfc7db3359db2298faa9)), closes [#680](https://github.com/knowledgepixels/nanodash/issues/680)
* **publish:** send protected nanopublications to the configured local instance ([a2aca77](https://github.com/knowledgepixels/nanodash/commit/a2aca77cbfe02083e6557ebc3b8f5dcebdbcc11a))
* **template:** judge a Gregorian value as it is being entered ([13d5476](https://github.com/knowledgepixels/nanodash/commit/13d5476f126f5f3ec0398f60b706c88803edb2b1))
* **template:** keep a corrected Gregorian value after a rejected one ([980d971](https://github.com/knowledgepixels/nanodash/commit/980d97176aa4ef056d6d97899c158c44c7716d04))
* **template:** name the part each Gregorian dropdown is waiting for ([97bd926](https://github.com/knowledgepixels/nanodash/commit/97bd92629412122f726545407a8c7f47caf34c83))
* **version check:** remember a failed lookup and keep it off the render path ([881e0a0](https://github.com/knowledgepixels/nanodash/commit/881e0a0df37b5cbe71bff03057dcc0b5ab8ad4e1)), closes [#600](https://github.com/knowledgepixels/nanodash/issues/600) [#686](https://github.com/knowledgepixels/nanodash/issues/686)

### Documentation

* **optional-statements:** record end-to-end verification ([d79ec3f](https://github.com/knowledgepixels/nanodash/commit/d79ec3f7f30acbc6dfcc5b001661167f6e6c1333)), closes [#691](https://github.com/knowledgepixels/nanodash/issues/691)

### Tests

* **publish:** give the protected-marker test its own session user ([c74764d](https://github.com/knowledgepixels/nanodash/commit/c74764db90eafed349a0718b56694cd40222c119))

### General maintenance

* setting next snapshot version [skip ci] ([80c8e02](https://github.com/knowledgepixels/nanodash/commit/80c8e02a212aabbc14761683bcc9a1ed2ab975b0))

### Refactoring

* **views:** route every result kind through addResultActions ([e2f4bc5](https://github.com/knowledgepixels/nanodash/commit/e2f4bc5ac87440989adb7af8d928a7d400bd41c4))

## [5.13.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.12.0...nanodash-5.13.0) (2026-09-04)

### Features

* add "partial" fill mode that discards non-matching source content ([9bc3149](https://github.com/knowledgepixels/nanodash/commit/9bc3149b288fbbce63ad3e011dc5041247a1dafb))
* allow any URI or a local name in agent placeholders ([6106b81](https://github.com/knowledgepixels/nanodash/commit/6106b811e546353c7a20eea021656a3e0ae04869)), closes [#652](https://github.com/knowledgepixels/nanodash/issues/652)
* offer "refresh now" on header views too ([72ff9b9](https://github.com/knowledgepixels/nanodash/commit/72ff9b9b736e1d7265fb8baaceed03c1acc377c3))
* offer every view-displays action in the space title menu ([#641](https://github.com/knowledgepixels/nanodash/issues/641)) ([a60541a](https://github.com/knowledgepixels/nanodash/commit/a60541a1c27deb4f8d5f7f088452ac7c3f6370cd))
* offer plain names in guided choices, leave restricted ones alone ([6aac2d0](https://github.com/knowledgepixels/nanodash/commit/6aac2d0251f9f5efc49a2ad9d91ea9b1ed7abbec))
* **publish form:** lock pre-filled values and statements ([#678](https://github.com/knowledgepixels/nanodash/issues/678)) ([4cbd323](https://github.com/knowledgepixels/nanodash/commit/4cbd3232f23bc187f04c5cd21cae873b9a74d312))
* support non-http(s) URI schemes (ipfs:, ipns:, did:, at:) ([209a068](https://github.com/knowledgepixels/nanodash/commit/209a068dc1c4c615f12bcae7a34c43e9888fc7b3)), closes [#655](https://github.com/knowledgepixels/nanodash/issues/655)
* transient pubinfo templates not carried over on supersede/override/derive/use ([6d44859](https://github.com/knowledgepixels/nanodash/commit/6d4485943d34645bf87aa23a30bc57ebbc658e53)), closes [#606](https://github.com/knowledgepixels/nanodash/issues/606) [#606](https://github.com/knowledgepixels/nanodash/issues/606)
* **view actions:** let an action lock the field it fills ([#678](https://github.com/knowledgepixels/nanodash/issues/678)) ([2d92b1b](https://github.com/knowledgepixels/nanodash/commit/2d92b1b154f91d43679fc492b3a30124898ff915))
* wire role revocation and detachment into the space About tab ([72da9ae](https://github.com/knowledgepixels/nanodash/commit/72da9aea688f340bec63109090dff676e66433b2)), closes [#639](https://github.com/knowledgepixels/nanodash/issues/639) [#129](https://github.com/knowledgepixels/nanodash/issues/129) [#639](https://github.com/knowledgepixels/nanodash/issues/639)

### Bug Fixes

* align the "mint locally" note with the value in a selected choice ([42d4789](https://github.com/knowledgepixels/nanodash/commit/42d47897e5f234e83bb78bb7b5239c361dd83b71))
* check for a new view version on a view display's "refresh now" ([095446f](https://github.com/knowledgepixels/nanodash/commit/095446f3b78451c73ab63023e07b8712d5a91fe4)), closes [#654](https://github.com/knowledgepixels/nanodash/issues/654)
* **choice fields:** no locally minted option for external URI placeholders ([f237ba3](https://github.com/knowledgepixels/nanodash/commit/f237ba3e8e563e5591bf2851d6855987ee61d0d8)), closes [#652](https://github.com/knowledgepixels/nanodash/issues/652) [#676](https://github.com/knowledgepixels/nanodash/issues/676)
* don't number introduced resources in repeatable groups ([55e89a2](https://github.com/knowledgepixels/nanodash/commit/55e89a27fb69d64a7008eca5179d058c67ebf661)), closes [#651](https://github.com/knowledgepixels/nanodash/issues/651)
* re-resolve view definitions on a page-level "refresh now" ([b5695e9](https://github.com/knowledgepixels/nanodash/commit/b5695e9a8ef4a2dec5dfa728769b37293b2b50db)), closes [#622](https://github.com/knowledgepixels/nanodash/issues/622)
* read the part view-displays query from its view, not a constant ([a1562ab](https://github.com/knowledgepixels/nanodash/commit/a1562abc6bf599f49377912ca6bb1ee5f7f2aed1)), closes [#664](https://github.com/knowledgepixels/nanodash/issues/664)
* refresh the list of view displays before the views themselves ([993f326](https://github.com/knowledgepixels/nanodash/commit/993f326eb2e479687179af388fa95d522b561820))
* release post-publish refreshes on ingest confirmation instead of a blind delay ([dc89394](https://github.com/knowledgepixels/nanodash/commit/dc893944145f7b42618bde5fa7038a2cd2a5e21f)), closes [#629](https://github.com/knowledgepixels/nanodash/issues/629) [#629](https://github.com/knowledgepixels/nanodash/issues/629)
* route query-result links for non-http(s) URIs to the resolver too ([4307d8f](https://github.com/knowledgepixels/nanodash/commit/4307d8fbfdf19fd1d0087f15f25ee908b8f1caa7)), closes [#655](https://github.com/knowledgepixels/nanodash/issues/655)
* **section anchors:** leave the page counter out of the copied link ([a167b0f](https://github.com/knowledgepixels/nanodash/commit/a167b0f5294b2c4231e4bfb4e07d362f03f17608)), closes [#650](https://github.com/knowledgepixels/nanodash/issues/650)
* **section anchors:** leave the session id out of the copied link too ([9d88700](https://github.com/knowledgepixels/nanodash/commit/9d8870055bb70563b8d68b6ce6d8ed31651bb02e)), closes [#650](https://github.com/knowledgepixels/nanodash/issues/650)
* show the update spinner for a refresh the user asked for ([81c1d23](https://github.com/knowledgepixels/nanodash/commit/81c1d2340fcb91203a30b4ed6d2a9369155cf147))
* sit the header view's refresh spinner on the title's baseline ([dce479b](https://github.com/knowledgepixels/nanodash/commit/dce479bf19c389bf263b3a0938572bf6f28f41d9))
* size date, time and time zone fields to their content ([3ffb42c](https://github.com/knowledgepixels/nanodash/commit/3ffb42c15161d139df31c1af6d0676c2757c87b3))
* stop a query-form view's "refresh now" from re-rendering the page ([66e35d9](https://github.com/knowledgepixels/nanodash/commit/66e35d9048088b0dc2da8e2176e10e867e8fa394))
* **view tables:** make ordering by a column visible and correct ([8c20503](https://github.com/knowledgepixels/nanodash/commit/8c20503a223fb230e3c9fc9190f9c271f5f0b528)), closes [#673](https://github.com/knowledgepixels/nanodash/issues/673)

### Tests

* read the test nanopublications from the nanopub test suite ([72f3505](https://github.com/knowledgepixels/nanodash/commit/72f3505a25546987bcbaf1e90cedb1361c37e09f)), closes [#619](https://github.com/knowledgepixels/nanodash/issues/619) [#620](https://github.com/knowledgepixels/nanodash/issues/620) [Nanopublication/nanopub-testsuite#6](https://github.com/Nanopublication/nanopub-testsuite/issues/6) [#620](https://github.com/knowledgepixels/nanodash/issues/620)
* require the grlc query template rather than skipping without it ([80f7ce4](https://github.com/knowledgepixels/nanodash/commit/80f7ce4ef3cdae997ab9d464c95c2506c2110cf6)), closes [Nanopublication/nanopub-testsuite#5](https://github.com/Nanopublication/nanopub-testsuite/issues/5) [#620](https://github.com/knowledgepixels/nanodash/issues/620)

### Build and continuous integration

* **deps:** update nanopub-java to 1.94.0 ([ed01f64](https://github.com/knowledgepixels/nanodash/commit/ed01f6487126354c0bb577f66f8c642288b0474b)), closes [#671](https://github.com/knowledgepixels/nanodash/issues/671)

### General maintenance

* setting next snapshot version [skip ci] ([769be83](https://github.com/knowledgepixels/nanodash/commit/769be830ba90f94755d05a23b2b917c179a36c02))

## [5.12.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.11.1...nanodash-5.12.0) (2026-08-25)

### Features

* allow inline SVG in HTML snippets from queries ([cd4bc31](https://github.com/knowledgepixels/nanodash/commit/cd4bc31dccb768a305739b1ad5162c61fe1a0385))
* allow SVG markup as a profile picture ([#634](https://github.com/knowledgepixels/nanodash/issues/634)) ([e1234c2](https://github.com/knowledgepixels/nanodash/commit/e1234c207158c49e7557b382c5dcbfb1d0113dfe))
* give the error page a way onward ([db22dc6](https://github.com/knowledgepixels/nanodash/commit/db22dc67e0184dfc222a43650d0039596951e2a1)), closes [#616](https://github.com/knowledgepixels/nanodash/issues/616)
* never-evicting per-entry store behind the API cache ([7db90ca](https://github.com/knowledgepixels/nanodash/commit/7db90ca41778a679a675471e8fc4a02564f8d1e8)), closes [#570](https://github.com/knowledgepixels/nanodash/issues/570)
* page-level refresh action and page-structure spinner ([#622](https://github.com/knowledgepixels/nanodash/issues/622)) ([cd9b690](https://github.com/knowledgepixels/nanodash/commit/cd9b6900863dfdbad1a4f1cf0b76d03bd133dd3f))
* profile pictures for spaces and maintained resources ([#632](https://github.com/knowledgepixels/nanodash/issues/632)) ([fc48e39](https://github.com/knowledgepixels/nanodash/commit/fc48e39767eaf00b411f7a72014b972eb8a165f1))
* show `/publish?...` links from views as buttons ([f80b6ea](https://github.com/knowledgepixels/nanodash/commit/f80b6ea1c08a3a3a5b9d46ee7d1e20d72c172e18)), closes [#628](https://github.com/knowledgepixels/nanodash/issues/628)
* **SourceNanopub:** update nanopub element with additional data for RDFa parsers ([47d194b](https://github.com/knowledgepixels/nanodash/commit/47d194b53ed337aa63565ae1c28a4e689aee673b))
* surface introduced-but-unapproved users as pending ([#625](https://github.com/knowledgepixels/nanodash/issues/625)) ([d48abac](https://github.com/knowledgepixels/nanodash/commit/d48abac7e532f9f83fe348335d233e2b45e93f69)), closes [nanopub-query#195](https://github.com/knowledgepixels/nanopub-query/issues/195)
* **template:** check the SPARQL of a query before it is published ([b66a296](https://github.com/knowledgepixels/nanodash/commit/b66a29648532dc5e960db0f45a1a506469a5a162)), closes [#615](https://github.com/knowledgepixels/nanodash/issues/615)

### Bug Fixes

* borderless entry-action chevrons on item list views ([9afff08](https://github.com/knowledgepixels/nanodash/commit/9afff080a4318a618498631ff8967d135fbd09b7))
* don't list a nanopublication as its own newer version ([4d871b7](https://github.com/knowledgepixels/nanodash/commit/4d871b7299ad82525d313199267039860e95252e))
* **ExplorePage:** recognise terms published with the legacy part-of term ([be71dc0](https://github.com/knowledgepixels/nanodash/commit/be71dc0f03785ef6caf336ffbade07823721c24e)), closes [#511](https://github.com/knowledgepixels/nanodash/issues/511)
* keep SVG paint that is declared in style attributes ([39a7339](https://github.com/knowledgepixels/nanodash/commit/39a7339fcf11188367b008fa1394c3ed45a52c95))
* parse literal serializations without overflowing the stack ([a86360f](https://github.com/knowledgepixels/nanodash/commit/a86360f9868cb37c7b6b0bf2701766f4ccec0130))
* **QueryApiAccess:** point get-parts at the version reading both part-of terms ([94aab6b](https://github.com/knowledgepixels/nanodash/commit/94aab6b58edb111bd56bbecb938679e8a2731c68)), closes [#511](https://github.com/knowledgepixels/nanodash/issues/511)
* **QueryPage:** explain why a query can't be loaded instead of failing ([cfdb06e](https://github.com/knowledgepixels/nanodash/commit/cfdb06edd926c7d868259444b27f11328adf4883)), closes [#284](https://github.com/knowledgepixels/nanodash/issues/284)
* refresh the acted-on view, not the whole page structure ([#622](https://github.com/knowledgepixels/nanodash/issues/622)) ([b5a44d7](https://github.com/knowledgepixels/nanodash/commit/b5a44d751636236a7f094c2aa30315fd2751b325))
* right-align space/resource profile pictures in header row ([2864a36](https://github.com/knowledgepixels/nanodash/commit/2864a36456d25dc0542a057ad5c11d7fe0f7e8b3))
* shorten pending-approval banner to one line ([956e19b](https://github.com/knowledgepixels/nanodash/commit/956e19bc639b5f68d50c2902005efa7a1227c635))
* strip HTML and drop SVG from generated nanopublication labels ([51a1618](https://github.com/knowledgepixels/nanodash/commit/51a161845b50ed436a077e0de63dfe92cc801a7f))
* URL-decode fallback term labels on /part page ([#621](https://github.com/knowledgepixels/nanodash/issues/621)) ([133cee8](https://github.com/knowledgepixels/nanodash/commit/133cee88c640e059a64616041d4c2d16200292ae))

### General maintenance

* setting next snapshot version [skip ci] ([fade39d](https://github.com/knowledgepixels/nanodash/commit/fade39db66cbdd7796ce5edd3cddea82fffb49e6))

### Style improvements

* put the page-structure spinner right of the title dropdown ([05064ea](https://github.com/knowledgepixels/nanodash/commit/05064eaf83a2a592f394d5973f1c6b2f175a96a1))

### Refactoring

* **test:** take the query template fixture from the nanopub test suite ([944c286](https://github.com/knowledgepixels/nanodash/commit/944c2865a87ab1c46c91b337f80f0b6e0a110fe7)), closes [Nanopublication/nanopub-testsuite#5](https://github.com/Nanopublication/nanopub-testsuite/issues/5) [#615](https://github.com/knowledgepixels/nanodash/issues/615)

## [5.11.1](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.11.0...nanodash-5.11.1) (2026-08-20)

### Dependency updates

* **deps:** update nanopub-java to 1.92.0 ([9d812aa](https://github.com/knowledgepixels/nanodash/commit/9d812aa2b4d7cd00ec3875b0055b635a10fa620e))

### Bug Fixes

* keep the cached map when a refresh fails ([c261a06](https://github.com/knowledgepixels/nanodash/commit/c261a0654a43233540a2dd01bd779b9be28681bc))

### General maintenance

* setting next snapshot version [skip ci] ([375f916](https://github.com/knowledgepixels/nanodash/commit/375f916c07a1beac86c54fdd502452cb67b1bba9))

## [5.11.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.10.0...nanodash-5.11.0) (2026-08-19)

### Features

* persist caches across restarts for a warm start ([#570](https://github.com/knowledgepixels/nanodash/issues/570)) ([62cab72](https://github.com/knowledgepixels/nanodash/commit/62cab72de48b9fb82111a39b8257b777146b6102))
* show outdated view results with a spinner instead of a bare spinner ([#599](https://github.com/knowledgepixels/nanodash/issues/599)) ([b492cd3](https://github.com/knowledgepixels/nanodash/commit/b492cd3d35e5e586bd80667e1bafb4ae142b36ae))
* show the publish button as busy while publishing ([c748b2e](https://github.com/knowledgepixels/nanodash/commit/c748b2ee6df3db072e5596805c3db4218d346aa9))
* show the same update indicator for every kind of view update ([e7032d5](https://github.com/knowledgepixels/nanodash/commit/e7032d5abef978c872f0452801444c3f7a303eb5))

### Bug Fixes

* **AjaxZonedDateTimePicker:** empty the fields when the value is cleared ([e56173d](https://github.com/knowledgepixels/nanodash/commit/e56173d4a48a17666cf564c6d6cefdf3d320083b))
* **AjaxZonedDateTimePicker:** group the zone choices by current offset ([250069d](https://github.com/knowledgepixels/nanodash/commit/250069d5cdad7cb382b7cadadf0cdc4036b2b617))
* **AjaxZonedDateTimePicker:** keep the entered value when the form comes back ([12fbe7f](https://github.com/knowledgepixels/nanodash/commit/12fbe7f3ad298b7072847ce5edeb8e1fe64c542c))
* **AjaxZonedDateTimePicker:** open the pickers from field and icon alike ([4687d14](https://github.com/knowledgepixels/nanodash/commit/4687d142528f5b4983b3055c77a54d79010ef0c1))
* **AjaxZonedDateTimePicker:** preselect the user's time zone ([c6154d0](https://github.com/knowledgepixels/nanodash/commit/c6154d0467d47cdd2dc7329945968ac968e0a3ac)), closes [#596](https://github.com/knowledgepixels/nanodash/issues/596)
* apply auto Local Resource treatment to introduced/embedded resources ([2528232](https://github.com/knowledgepixels/nanodash/commit/25282321f83e0cc3a5ba4f2e1f57ba20c1e78a8d)), closes [#602](https://github.com/knowledgepixels/nanodash/issues/602)
* do not add a level to the page when a view is refreshed ([6f94f0d](https://github.com/knowledgepixels/nanodash/commit/6f94f0d74516ed28c38a64b68a13732e80107ae0))
* **explore:** show "use this template..." only for full template definitions ([3b628ac](https://github.com/knowledgepixels/nanodash/commit/3b628ac6787f92c187b69eeb846935968e8c4214)), closes [#597](https://github.com/knowledgepixels/nanodash/issues/597)
* give style.css a URL that changes when the file does ([0074711](https://github.com/knowledgepixels/nanodash/commit/00747115722174d669d1254d00b8350d58f6481e))
* keep the filter field in place while a view's spinner shows ([099c0fa](https://github.com/knowledgepixels/nanodash/commit/099c0fa9d8908e11b00553ed29b08e97da8475c8))
* **LiteralDateTimeItem:** stop asking for seconds ([60ffc3a](https://github.com/knowledgepixels/nanodash/commit/60ffc3a77d428ecfee7f21e6f80bfdfabf237a22))
* offer the pending-members approve action for every tier, not only admins ([2c02a2d](https://github.com/knowledgepixels/nanodash/commit/2c02a2d91043a7c12dfaa6c28f90183db777c3ef)), closes [#603](https://github.com/knowledgepixels/nanodash/issues/603) [#603](https://github.com/knowledgepixels/nanodash/issues/603)
* refresh a view that is inside a wrapper, not the wrapper's content ([069b559](https://github.com/knowledgepixels/nanodash/commit/069b5598c5d22c959c2d816a3a16a5b4e6007ba1))
* refresh a view where it stands instead of re-rendering the page ([fd4aaa0](https://github.com/knowledgepixels/nanodash/commit/fd4aaa09a033b0c4fbfe87c116ecbbba5c81405e))
* render a lazily loaded view where a directly rendered one sits ([859e3a9](https://github.com/knowledgepixels/nanodash/commit/859e3a97e7b302900e56f01356fd3d2847895f6a))
* resolve recommended prov/pubinfo templates to their latest versions ([6e8a2b0](https://github.com/knowledgepixels/nanodash/commit/6e8a2b013a7cb23a0cf589d097d47cc3ae7ebd9a)), closes [#585](https://github.com/knowledgepixels/nanodash/issues/585)
* stop the About tab from reloading itself on every visit ([3c00049](https://github.com/knowledgepixels/nanodash/commit/3c00049dc43f8d96a750a67071c8c951ae1bd4b2))

### Documentation

* correct preference keys for remote MCP and Claude chat ([8d1be46](https://github.com/knowledgepixels/nanodash/commit/8d1be46f38332edb3688a20f0c3c5621e4a06525))

### Performance improvements

* keep request threads off the network waits ([7b4883f](https://github.com/knowledgepixels/nanodash/commit/7b4883f0a60bd6d277c7bfc35918da69f7167ef2))

### General maintenance

* **AboutSpacePanel:** update maintaine-resources-view URI ([b56f9ee](https://github.com/knowledgepixels/nanodash/commit/b56f9eeb52d7a291ec2f27f00a4419e84fb486f7))
* setting next snapshot version [skip ci] ([35c9f81](https://github.com/knowledgepixels/nanodash/commit/35c9f81e8317b530d1c99cea714961f3babf41f9))

## [5.10.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.9.0...nanodash-5.10.0) (2026-08-14)

### Features

* chat context, latest-version tools, WebFetch, stop button ([622d3b2](https://github.com/knowledgepixels/nanodash/commit/622d3b218c8bb65337b098082e02ed19561f3f2d))
* chat with local Claude Code via MCP endpoint ([8ed1c60](https://github.com/knowledgepixels/nanodash/commit/8ed1c60626212990fac36d2674d7d6627986606f))
* docked Claude chat panel on all pages ([df950e1](https://github.com/knowledgepixels/nanodash/commit/df950e1a3d65163bad3030c10527557305e4849d))
* forward to declared space/resource page after publishing ([7405eca](https://github.com/knowledgepixels/nanodash/commit/7405eca202f6d3f19ac38860c20f016daa70ebfd)), closes [#594](https://github.com/knowledgepixels/nanodash/issues/594)
* markdown chat rendering, open_page + prepare_publication tools ([e2ea211](https://github.com/knowledgepixels/nanodash/commit/e2ea211db94729f94048428cb962a663137ef056))
* remote MCP access with per-user tokens, repeatable-row prefill ([e21decf](https://github.com/knowledgepixels/nanodash/commit/e21decfbafd97a58314404c95246ac12807e7b16))
* replace nav tabs with home-page view sections ([210a3a5](https://github.com/knowledgepixels/nanodash/commit/210a3a5b7832582f8444ad593765838e257fff4a))

### General maintenance

* setting next snapshot version [skip ci] ([42c63b2](https://github.com/knowledgepixels/nanodash/commit/42c63b2fef1aa391e73fb183442bc0dcc3fa5ca0))

## [5.9.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.8.0...nanodash-5.9.0) (2026-08-12)

### Features

* add space-/namespace-dependent prefixes support in templates ([fdaee4e](https://github.com/knowledgepixels/nanodash/commit/fdaee4e8da835db9dcf53aa66124da254f439097))
* **download:** rename Raw tab to Download and add HTML/RTF/PDF page export ([#578](https://github.com/knowledgepixels/nanodash/issues/578)) ([63bf539](https://github.com/knowledgepixels/nanodash/commit/63bf539229820ab5890b91b91356513d82689a6f))
* **views:** generate fragment identifiers for display view sections ([65399b8](https://github.com/knowledgepixels/nanodash/commit/65399b882c25976fd7f946ccfe73b9cf31e00233))

### Bug Fixes

* add component model sync for restricted placeholder when context is not defined ([fb28571](https://github.com/knowledgepixels/nanodash/commit/fb28571ad6cbc1f0cdbace70d38a937c83d2b2ee))
* **calendar:** base subscribe URLs on the configured website URL ([b16d340](https://github.com/knowledgepixels/nanodash/commit/b16d340bec532b07361579e97d4a730ed72056b8))
* carry the home resource as navigation context on the home page ([53c5aca](https://github.com/knowledgepixels/nanodash/commit/53c5acaea05ff3682c20758f2eb8427ee555dec6))
* improve dynamic prefix handling for local resources in templates ([dcf2a2a](https://github.com/knowledgepixels/nanodash/commit/dcf2a2a37640eb23a3fe8bbb40870d33400b8b48))
* keep introduced-resource IRI on supersede/override for marker templates ([0394e6e](https://github.com/knowledgepixels/nanodash/commit/0394e6e7e7c625db04e59e93f3aeaad55b1c8f1c)), closes [TemplateContext#processValue](https://github.com/knowledgepixels/TemplateContext/issues/processValue) [Template#tagIfUntypedLocal](https://github.com/knowledgepixels/Template/issues/tagIfUntypedLocal) [ValueFiller#transform](https://github.com/knowledgepixels/ValueFiller/issues/transform) [#549](https://github.com/knowledgepixels/nanodash/issues/549)
* **links:** carry the navigation context on version and explore links ([3a3fa90](https://github.com/knowledgepixels/nanodash/commit/3a3fa904ab19a65cbee24d88be6ba8aacd01a7b6))
* only show the prefixLabel when the context is set ([8c03bd1](https://github.com/knowledgepixels/nanodash/commit/8c03bd169175107ef666169c657e4b1c81d24d0a))
* prioritize context parameter over param_<postFix> ([614d1ef](https://github.com/knowledgepixels/nanodash/commit/614d1ef338fe9deaefb6e5229915374649834ed9))
* **status-line:** recognize newer versions governed by a space ([c0fad10](https://github.com/knowledgepixels/nanodash/commit/c0fad10b54940f19386767dd03d246c69eb3af2b)), closes [#584](https://github.com/knowledgepixels/nanodash/issues/584)
* **views:** anchor the view sections of the About and Explore tabs ([1f97dea](https://github.com/knowledgepixels/nanodash/commit/1f97deaeb9be14084d861c3438916790ee953c4c))
* **views:** anchor view sections on pages that build their own panels ([470c56b](https://github.com/knowledgepixels/nanodash/commit/470c56b4b3c547698a9b5c5965f4ae166c1d4ed5))
* **views:** derive section anchors from the heading actually shown ([8a78b29](https://github.com/knowledgepixels/nanodash/commit/8a78b297581961970535499c04fdbe7871134278))
* **views:** keep letterlike emoji out of section anchors ([9c9cf3f](https://github.com/knowledgepixels/nanodash/commit/9c9cf3faa88d258d98b7014228ae39d52cee03bf))
* **views:** let clicks reach the section anchor of nanopub-set views ([01b43dc](https://github.com/knowledgepixels/nanodash/commit/01b43dcb99f9d20c32e926b5369e45e97ae24b56))

### Build and continuous integration

* **deps:** lock file maintenance ([bd74f45](https://github.com/knowledgepixels/nanodash/commit/bd74f45d37cc7223f0494e0b54f6682df0c1c318))
* **release:** update Node.js to v24.11.1 ([bddc31a](https://github.com/knowledgepixels/nanodash/commit/bddc31a24ad07f33821aab578d4b8109cc3bd0ee))

### General maintenance

* setting next snapshot version [skip ci] ([922f88b](https://github.com/knowledgepixels/nanodash/commit/922f88bc2fcddf329608e3ac704a9b88d6013407))

## [5.8.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.7.0...nanodash-5.8.0) (2026-07-30)

### Features

* add calendar dropdown action for adding en Event to the calendar (through .ics file or Google calendar) ([8dd6c0b](https://github.com/knowledgepixels/nanodash/commit/8dd6c0b08d69293dd71a549c7550be9461bce86f))
* add Google, Outlook and webcal calendar URL builders ([c4b5364](https://github.com/knowledgepixels/nanodash/commit/c4b5364801a84e7dec710e25a39069ac21a8950e))
* add iCalendar event model and RFC 5545 writer ([8c3fdb2](https://github.com/knowledgepixels/nanodash/commit/8c3fdb224b2a18a4ed9d4d658e77370eadef15bc))
* enhance calendar event functionality with title and location support ([88702c6](https://github.com/knowledgepixels/nanodash/commit/88702c6a7218a5db20f396a3c0f5f46bca9a520a))
* **ErrorPage:** show details about what went wrong ([3bee6c9](https://github.com/knowledgepixels/nanodash/commit/3bee6c9c98a9d4aeb5f2ec2e6c877122af2613b3)), closes [#270](https://github.com/knowledgepixels/nanodash/issues/270)
* **NanopubLookup:** classify why a nanopub lookup failed, under a time budget ([c89c4c1](https://github.com/knowledgepixels/nanodash/commit/c89c4c164af49ebae169d756f607d33fadc6120f)), closes [#270](https://github.com/knowledgepixels/nanodash/issues/270)
* **NanopubNotFoundPage:** add page for nanopubs missing from the network ([cce4cd1](https://github.com/knowledgepixels/nanodash/commit/cce4cd1d31ba7035733b6388642579b46d8376fe)), closes [#270](https://github.com/knowledgepixels/nanodash/issues/270)
* offer add-to-calendar and subscribe-to-events on space pages ([f5f73f6](https://github.com/knowledgepixels/nanodash/commit/f5f73f64e279446303227548afad9fe64d1a5042))
* read event location and all-day dates from space definitions ([4f8a593](https://github.com/knowledgepixels/nanodash/commit/4f8a593004c820ef10d13e78b3157057b0edb4dd))
* serve space calendars and event feeds at /calendar.ics ([0f12b70](https://github.com/knowledgepixels/nanodash/commit/0f12b70b2e9b24b4f94a6c7c0da63b89df7c3303))
* **spaces:** turn calendar menu into space title menu with submenus and config shortcuts ([fb66363](https://github.com/knowledgepixels/nanodash/commit/fb66363caf1bdf1f11373003cfffa114dc4da06b))
* **views:** add header views (gen:HeaderView) with title, description, and actions ([fb645b7](https://github.com/knowledgepixels/nanodash/commit/fb645b71589c9e5727d060c815889935b0ff5ca1)), closes [#572](https://github.com/knowledgepixels/nanodash/issues/572) [#572](https://github.com/knowledgepixels/nanodash/issues/572)
* **views:** switch Content-tab displays to unresolved query with client-side version resolution ([23f7114](https://github.com/knowledgepixels/nanodash/commit/23f71146011200880b893aa88c064fec4e77c70b))

### Bug Fixes

* **ExplorePage, ViewPage:** route unresolvable nanopubs to the not-found page ([b78e1f6](https://github.com/knowledgepixels/nanodash/commit/b78e1f6851a4513486d544a2aa8f5333f423bcb6)), closes [#270](https://github.com/knowledgepixels/nanodash/issues/270)
* **lookup:** allow hyphens in OpenAIRE endpoint path when deriving URIs ([fbb044e](https://github.com/knowledgepixels/nanodash/commit/fbb044e4eb4f9a713ad7afe51161549e4b90deec))
* remove event identification logic from Column populateItem class ([dc69da0](https://github.com/knowledgepixels/nanodash/commit/dc69da0636f4d7a355f760a2a662e56bde0469be))
* resolve space types from the root assertion ([fc2f1b9](https://github.com/knowledgepixels/nanodash/commit/fc2f1b954fa25bb3ae8961e6fea1544901945822))
* strip session ids from absolute page URLs ([61ed9db](https://github.com/knowledgepixels/nanodash/commit/61ed9dbeaf2f4e293962b42f32ec5d36e012e7d7))
* **views:** lay out view groups on CSS grid to avoid float-drop whitespace ([b2e9062](https://github.com/knowledgepixels/nanodash/commit/b2e90625b5ea685e404d0cb558fb7ff1c55a1edb))

### Documentation

* describe the calendar integration design ([a9753da](https://github.com/knowledgepixels/nanodash/commit/a9753da6e22c9574f91c8636ae12acc0b73d51b8))

### General maintenance

* add calendar dropdown component for action selection ([1398ec7](https://github.com/knowledgepixels/nanodash/commit/1398ec7ba03233257fc06185b9936267c99427b5))
* add DateTimeCalendarCell component with .ics download and Google Calendar integration ([704fade](https://github.com/knowledgepixels/nanodash/commit/704fade0102ef9603bd454d3c2659198e84cbdd4))
* setting next snapshot version [skip ci] ([fa1e6a0](https://github.com/knowledgepixels/nanodash/commit/fa1e6a04722ec8f946b12417eaa187faf265214b))

### Style improvements

* **views:** tighten view item padding, add 30px gap above section headers ([e0df9c1](https://github.com/knowledgepixels/nanodash/commit/e0df9c1c1ab9454e317979b804cfc046e7b398d2))

### Refactoring

* drop datetime-string sniffing for calendar cells ([2cbaf8a](https://github.com/knowledgepixels/nanodash/commit/2cbaf8aeb53db0706951ca955eb643ad09a59fa7))
* **NanopubLookup:** identify artifact codes via trustyuri-java ([bc4a73e](https://github.com/knowledgepixels/nanodash/commit/bc4a73ef1e0e0ce43f321d01c86aa3e5ff2c6721)), closes [#270](https://github.com/knowledgepixels/nanodash/issues/270)

## [5.7.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.6.0...nanodash-5.7.0) (2026-07-28)

### Features

* allow artifact-code wildcard IRIs in local-resource choice dropdowns ([86a7489](https://github.com/knowledgepixels/nanodash/commit/86a74897b737318980de8b422a5be20cdb0deae8))
* language-tag picker for literal placeholders ([f07c8a0](https://github.com/knowledgepixels/nanodash/commit/f07c8a0b6d2d46693c37205affbea96f2bb42486))
* **PreviewPage:** prevent publishing of non-latest nanopublications from preview ([b9effcb](https://github.com/knowledgepixels/nanodash/commit/b9effcbbae3d93989b9ae72a56f4d288028b3577))
* **PublishForm, GenPublishPage, PreviewPage, PublishPage:** implement checks for superseding/overriding only on the latest nanopublication version ([3b44daf](https://github.com/knowledgepixels/nanodash/commit/3b44daf57dd0d24dd811cf1c47d303b3c0ba27c9))
* **PublishForm, PreviewPage:** add check for latest nanopublication version when overriding in addition to superseding (no longer checking on retraction) ([fa5d246](https://github.com/knowledgepixels/nanodash/commit/fa5d24620c530fb21f9030b41fd7e67c88808f7c))
* **PublishForm:** disable preview/publish on update/retract action of a nanopub that has a newer version ([2a50c2b](https://github.com/knowledgepixels/nanodash/commit/2a50c2b04e6203c79af0b456e10d15c39ff74f9c))
* report and block templates with literals in subject/predicate position ([b0ec11f](https://github.com/knowledgepixels/nanodash/commit/b0ec11f36d2d7bead9682ac9157b64deaa76897d))
* **Utils:** add date checker for date only literals ([74eb7eb](https://github.com/knowledgepixels/nanodash/commit/74eb7eb680bbb8176e3c42bf024070d0677dd1a9))

### Bug Fixes

* keep literal placeholder values with datatypes other than date/dateTime ([30114c1](https://github.com/knowledgepixels/nanodash/commit/30114c1ee78112a63c031ac4a7b3a09796cb25fd)), closes [#564](https://github.com/knowledgepixels/nanodash/issues/564)
* reinstate typed-literal branch lost in [#559](https://github.com/knowledgepixels/nanodash/issues/559) merge ([20aada9](https://github.com/knowledgepixels/nanodash/commit/20aada9091c1bb2c7a0b733ce0efb0fc8ef28a1e)), closes [#565](https://github.com/knowledgepixels/nanodash/issues/565) [#564](https://github.com/knowledgepixels/nanodash/issues/564)

### Documentation

* design for language-tag picker on literal placeholders ([809bff5](https://github.com/knowledgepixels/nanodash/commit/809bff55b85f634e74e79387a9d6420872f63353))
* design for local Claude Code chat via MCP (Tier 2 of [#434](https://github.com/knowledgepixels/nanodash/issues/434)) ([e89f67f](https://github.com/knowledgepixels/nanodash/commit/e89f67f90fcfffee171155eacb29bc44bfb46960))

### Tests

* add date and datetime literal validation tests ([89d3522](https://github.com/knowledgepixels/nanodash/commit/89d3522386b7c3f12a4a28e9672db74f0d9d4163))
* **UtilsTest:** remove test for incomplete time ([b16ec84](https://github.com/knowledgepixels/nanodash/commit/b16ec84aa08e879cfeb9529fe65bb3e24df2539a))

### General maintenance

* add OutdatedSourceErrorItem panel to handle non-latest nanopublication errors ([f8be3d5](https://github.com/knowledgepixels/nanodash/commit/f8be3d5f8ab0dc93023cc10f476839fde61b7d42))
* **NanopubAction:** update template URI for approval, comment, and retraction ([e44cc4a](https://github.com/knowledgepixels/nanodash/commit/e44cc4aa916ceef7f348bfcd1bb4a807a53a41a6))
* **QueryResult:** update date handling to use consistent date format for date/datetime literals ([660f206](https://github.com/knowledgepixels/nanodash/commit/660f206493e786bffe47a1f63eee6e078d49c6f7))
* setting next snapshot version [skip ci] ([16a3e7a](https://github.com/knowledgepixels/nanodash/commit/16a3e7a11bf148bae3af2c11ca0252c656958e20))

### Refactoring

* **PublishForm:** reuse existing method for latest version check ([cc4285c](https://github.com/knowledgepixels/nanodash/commit/cc4285c5c18a95f4ef27f15d610f4b18a6fc7703))

## [5.6.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.5.1...nanodash-5.6.0) (2026-07-14)

### Features

* support optional statements inside statement groups ([6243658](https://github.com/knowledgepixels/nanodash/commit/62436580719648de5d3ea940bd1105ea88972861))
* treat untyped local IRIs in template statements as local resources ([43d0fa1](https://github.com/knowledgepixels/nanodash/commit/43d0fa102a36ee4c2a621e9d3ba8679b84a4a06c)), closes [#551](https://github.com/knowledgepixels/nanodash/issues/551)

### Bug Fixes

* fail cleanly on templates with memberless grouped statements ([51a21ba](https://github.com/knowledgepixels/nanodash/commit/51a21bab762f3b7d562e39cf27f12eb13d013b28))
* prevent ApiCache metadata wipe on entry replacement causing home page hang ([1a7a7a2](https://github.com/knowledgepixels/nanodash/commit/1a7a7a2cf8c5489d8d321de213e58d9478be6016))

### Documentation

* design draft for optional statements inside statement groups ([d227dbc](https://github.com/knowledgepixels/nanodash/commit/d227dbc32ebcef804c9d0f109456ec40a406f928))

### General maintenance

* setting next snapshot version [skip ci] ([aeac640](https://github.com/knowledgepixels/nanodash/commit/aeac640f2f471dee3e321cf88475c0bf911ba088))

## [5.5.1](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.5.0...nanodash-5.5.1) (2026-07-09)

### Bug Fixes

* keep optional introduced placeholders fillable on supersede ([f265d37](https://github.com/knowledgepixels/nanodash/commit/f265d377447146163a1f3118cd52d7b9a72b3b79)), closes [#549](https://github.com/knowledgepixels/nanodash/issues/549)

### General maintenance

* setting next snapshot version [skip ci] ([1cb62f1](https://github.com/knowledgepixels/nanodash/commit/1cb62f1986bd8c06e6aed025453b6096797ce72a))

## [5.5.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.4.0...nanodash-5.5.0) (2026-07-09)

### Features

* add full-screen menu entry linking any view to /view-results ([318daa6](https://github.com/knowledgepixels/nanodash/commit/318daa6e63090d3537703cdee5cccedde4193588))
* add query-form views (gen:QueryFormView) with view-results page ([f137c90](https://github.com/knowledgepixels/nanodash/commit/f137c9052e708246946efa61d9aa154dfc281114))
* dedup governed version pairs in template listing queries ([f6be247](https://github.com/knowledgepixels/nanodash/commit/f6be24761319be33392c3d3685aacd37a280ba9d)), closes [nanopub-query#138](https://github.com/knowledgepixels/nanopub-query/issues/138)
* identify templates by embedded IRIs with dual-mode parser ([2842605](https://github.com/knowledgepixels/nanodash/commit/2842605b1e1fb3046056a9d7f24d64de34c4bb75)), closes [#544](https://github.com/knowledgepixels/nanodash/issues/544)
* list templates via node-anchored listing queries ([68fabfb](https://github.com/knowledgepixels/nanodash/commit/68fabfb6448d90080b8c992578a96c5243f5aa88)), closes [#544](https://github.com/knowledgepixels/nanodash/issues/544) [#545](https://github.com/knowledgepixels/nanodash/issues/545)
* render view actions for query-form views ([fb53909](https://github.com/knowledgepixels/nanodash/commit/fb5390948762184740d2487829e402c3e0702542))
* resolve governed template versions space-based ([2691c02](https://github.com/knowledgepixels/nanodash/commit/2691c026aad4441e700ba859f827fab3a853313d)), closes [#531](https://github.com/knowledgepixels/nanodash/issues/531) [#544](https://github.com/knowledgepixels/nanodash/issues/544)
* show non-query-form views full-screen as a single result panel ([d55ea30](https://github.com/knowledgepixels/nanodash/commit/d55ea30e1dafe87c5c78f60c45760a631bc6138f))
* support result- and entry-level actions on all view kinds ([39c9ede](https://github.com/knowledgepixels/nanodash/commit/39c9ede0f4dc3a9a424298665d4d49379c6f6980))

### Bug Fixes

* hide query fields for non-query-form views in full-screen mode ([6dd09f8](https://github.com/knowledgepixels/nanodash/commit/6dd09f80b1c6827baf021c475bd8595f1ad222b5))
* keep empty title hidden on nanopub-set views ([9a0b638](https://github.com/knowledgepixels/nanodash/commit/9a0b638d26490cdd20df629e02991c5d8e23a765))
* pre-fill view-action target with context on view-results page ([1de19bc](https://github.com/knowledgepixels/nanodash/commit/1de19bcd02d7ef2d7edd80a42a837aa00eb23bff))
* prevent action menu trigger from submitting enclosing form ([d36913f](https://github.com/knowledgepixels/nanodash/commit/d36913f4a73a694743fe48204f88188c14742243))
* show explicit query labels in full instead of truncating ([9f72e96](https://github.com/knowledgepixels/nanodash/commit/9f72e966909f04f04bdf29ad48318b93a9ce60eb))

### Documentation

* add design for embedded template identity and space governance ([3cb376d](https://github.com/knowledgepixels/nanodash/commit/3cb376d20eb365eba70c754853c6546f8259cc70)), closes [#544](https://github.com/knowledgepixels/nanodash/issues/544)

### Tests

* pin fill-machinery contract for meta-template node placeholder ([b8f7833](https://github.com/knowledgepixels/nanodash/commit/b8f783355844cfb1d54779658601861653fb6f59))

### General maintenance

* setting next snapshot version [skip ci] ([ea54c41](https://github.com/knowledgepixels/nanodash/commit/ea54c41b5362940aa57f5154509854a23cc0391a))

## [5.4.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.3.0...nanodash-5.4.0) (2026-07-06)

### Features

* auto-fill 'context' query param for content-tab view displays ([838bd8e](https://github.com/knowledgepixels/nanodash/commit/838bd8e3b6f7721992bb90b3a654346c705fc10a))
* governed version resolution in the view-displays query family ([60cd505](https://github.com/knowledgepixels/nanodash/commit/60cd5052ad3959c652cf9bba53dad2113e046fbf))
* persistent navigation context with back-link and post-publish forwarding ([d9131b7](https://github.com/knowledgepixels/nanodash/commit/d9131b7817efe26fbb45d52e4de8e450a831d973))
* recognize part membership of plain term IRIs via defining nanopub ([5c795b3](https://github.com/knowledgepixels/nanodash/commit/5c795b365d07a0ddc331b29fa15949a9c350488e))
* replace template-form '^' source links with dropdown menus ([fd800ea](https://github.com/knowledgepixels/nanodash/commit/fd800ea3b85e669abaa60729d669b71790ad166c))
* resolve space-governed view versions via gen:governedBy ([6975dfc](https://github.com/knowledgepixels/nanodash/commit/6975dfcb7874d626f4073de6f7eedc7c3fd76174))

### Bug Fixes

* keep navigation context on string-built statement links ([0a65bce](https://github.com/knowledgepixels/nanodash/commit/0a65bcede1d37e1ce953e9f1fd15d57a6cb3f4cb))
* make CI robust against Coveralls outages and flaky version fetch ([535334a](https://github.com/knowledgepixels/nanodash/commit/535334a56e3d53c974cd1a13f117aa17e43be083))
* treat home resource context as plain Home in navigation ([58b5e64](https://github.com/knowledgepixels/nanodash/commit/58b5e64fc65d17902c875ff702aced5001520151))
* unify artifact-code placeholder on derive ([#529](https://github.com/knowledgepixels/nanodash/issues/529)) ([342ff73](https://github.com/knowledgepixels/nanodash/commit/342ff7306039744d427286217689fabe9e87952e))

### Documentation

* add minimal implementation sketch for space-governed views ([b4c8b70](https://github.com/knowledgepixels/nanodash/commit/b4c8b70aad203fbc845b22e4ff13c829dbb73826))
* govern view versions via in-definition space-ID pin ([f888eae](https://github.com/knowledgepixels/nanodash/commit/f888eae91ad4371981d829510c4fdfd2c1a9a287))
* specify resolution-time membership, pin-as-floor, and opt-in governance modes ([e138572](https://github.com/knowledgepixels/nanodash/commit/e1385726d4c488eed2c9dd81e51eb48eaa46ba4f))

### General maintenance

* setting next snapshot version [skip ci] ([d61935a](https://github.com/knowledgepixels/nanodash/commit/d61935afef548131395f4bb3ee2fe561a870c7ee))
* update part view-displays view to latest head ([afb8fc1](https://github.com/knowledgepixels/nanodash/commit/afb8fc1abce6092a52ae285525f8452af0c187e7))

## [5.3.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.2.0...nanodash-5.3.0) (2026-07-02)

### Features

* emit role-direction pins in pubinfo from templates ([fefd908](https://github.com/knowledgepixels/nanodash/commit/fefd908b500b6fae07265ff5f1dde8a9694f7b91)), closes [#525](https://github.com/knowledgepixels/nanodash/issues/525) [nanopub-query#136](https://github.com/knowledgepixels/nanopub-query/issues/136)
* route ORCID URIs to the user page, keeping query-supplied labels ([a71f233](https://github.com/knowledgepixels/nanodash/commit/a71f23398c40b9aa56845b5dfdae2ccb97d07b2d))
* show namespace-declaring resource's part view for plain terms ([a153928](https://github.com/knowledgepixels/nanodash/commit/a1539286c2aa3a9e3a2bb92dacbcd6010be8cc4f))
* truncate over-long breadcrumb labels at 47 chars with ellipsis ([22ce805](https://github.com/knowledgepixels/nanodash/commit/22ce80550f4da6aed187d8ad6b05e0386436d278))
* truncate over-long entity labels in links, buttons, and breadcrumbs ([20df478](https://github.com/knowledgepixels/nanodash/commit/20df478f9905d0bc58def80cf73c09bda5f49188))

### Bug Fixes

* forward known resources to Content tab, not Explore ([6b37b91](https://github.com/knowledgepixels/nanodash/commit/6b37b91fd504314f87225371eab7fc5e22fa1ac2))
* guard ViewList view rendering so one broken view can't 500 the page ([053a424](https://github.com/knowledgepixels/nanodash/commit/053a42488fde220fade348012f5801a9d02624d6))
* reset root definition when deriving; add override fill mode ([9063a04](https://github.com/knowledgepixels/nanodash/commit/9063a046146980accb3446ea6d8af61d541b45fc)), closes [#527](https://github.com/knowledgepixels/nanodash/issues/527)
* show observers who also hold a higher-tier role ([fb4099c](https://github.com/knowledgepixels/nanodash/commit/fb4099cbf101496f0583d9db3efc87bbf6511136)), closes [nanodash#498](https://github.com/knowledgepixels/nanodash/issues/498) [#498](https://github.com/knowledgepixels/nanodash/issues/498)

### Documentation

* add design note for views as space-maintained resources ([3aef35e](https://github.com/knowledgepixels/nanodash/commit/3aef35ec0e985791f268ca2d3df0a1ed3ef2f287))
* merge views/presets governance into one concise design note ([797989a](https://github.com/knowledgepixels/nanodash/commit/797989a47cb8663f0a89817ab6d20fee4d657a56))

### General maintenance

* setting next snapshot version [skip ci] ([f31b1ba](https://github.com/knowledgepixels/nanodash/commit/f31b1ba1235f780744b09a4141d4d39be8c9d731))

## [5.2.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.1.2...nanodash-5.2.0) (2026-06-26)

### Features

* show general-info fallback on unconfigured space/resource pages ([845b620](https://github.com/knowledgepixels/nanodash/commit/845b6204b27614aaa68b3b60e22b950a12e099aa))
* strip parent/child word overlap in breadcrumb labels ([6f3af46](https://github.com/knowledgepixels/nanodash/commit/6f3af466b5a1a4d2e626e814f54bb5d9debf0fe2))

### Bug Fixes

* don't show "home resource not found" on a cold-cache race ([6d6d7e7](https://github.com/knowledgepixels/nanodash/commit/6d6d7e786731f5716059390be324ca306154c05a))
* keep .tooltip inline in result-table cells too ([3015bc8](https://github.com/knowledgepixels/nanodash/commit/3015bc86c3fdffdd62ed56eb26ff09da154abef3))

### Documentation

* add structural-position doc ([#279](https://github.com/knowledgepixels/nanodash/issues/279)) ([b43e40a](https://github.com/knowledgepixels/nanodash/commit/b43e40aace9534f5f1184fd73d07f5b5c396a666))

### General maintenance

* setting next snapshot version [skip ci] ([a6f6a83](https://github.com/knowledgepixels/nanodash/commit/a6f6a8308d51594cb5c92249fb46f6ad6f86daed))

## [5.1.2](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.1.1...nanodash-5.1.2) (2026-06-25)

### Bug Fixes

* backtracking matcher so grouped shared-placeholder statements unify ([#505](https://github.com/knowledgepixels/nanodash/issues/505)) ([4ad6a6d](https://github.com/knowledgepixels/nanodash/commit/4ad6a6d5a483f4c5b20c784918d329ce8053ec3e))
* distinguish repeated local resources by index in form labels ([04c8c7c](https://github.com/knowledgepixels/nanodash/commit/04c8c7cfec5cd1104282c3c5a6592179f71950ff))
* don't abort the whole template fill on one unification failure ([5925d3a](https://github.com/knowledgepixels/nanodash/commit/5925d3a10b0a3e81b5acd1a3c8c40ec05b1b3c5f))
* map expanded ~~~ARTIFACTCODE~~~ IRIs back to template form for lookups ([592a443](https://github.com/knowledgepixels/nanodash/commit/592a443ad15f682fe7e170d3c2f0e16decf845d2))
* pretty-print date-time literals in list views ([#496](https://github.com/knowledgepixels/nanodash/issues/496)) ([874416c](https://github.com/knowledgepixels/nanodash/commit/874416c7bdc97b4f4bed1b14d674ac9aa4c7aa54))
* pretty-print dates in multi-valued table cells and list-view output ([953ac86](https://github.com/knowledgepixels/nanodash/commit/953ac86be672efcc0eae57622328e18b491d3d59))
* simplify view-display authority gate to hasGoverningSpaceRef ([#510](https://github.com/knowledgepixels/nanodash/issues/510)) ([a8114df](https://github.com/knowledgepixels/nanodash/commit/a8114df176995cd365f5437e366130b279ef6e1b)), closes [nanopub-query#130](https://github.com/knowledgepixels/nanopub-query/issues/130) [#2](https://github.com/knowledgepixels/nanodash/issues/2) [#3](https://github.com/knowledgepixels/nanodash/issues/3)

### Documentation

* add SHACL alignment plan (templates ↔ SHACL) ([8689f6a](https://github.com/knowledgepixels/nanodash/commit/8689f6ad1faed4f4a74512cd23c2f0addfb57a13)), closes [#508](https://github.com/knowledgepixels/nanodash/issues/508) [#509](https://github.com/knowledgepixels/nanodash/issues/509)

### General maintenance

* resync view-displays-view sources to published heads ([#510](https://github.com/knowledgepixels/nanodash/issues/510)) ([913eea0](https://github.com/knowledgepixels/nanodash/commit/913eea075a64a9762d7eca1d0122d3ab000a60bf))
* setting next snapshot version [skip ci] ([e208410](https://github.com/knowledgepixels/nanodash/commit/e20841014681bbe6226e26f061061e22ead3b163))

### Style improvements

* use background:none for .message.plain ([e9e4732](https://github.com/knowledgepixels/nanodash/commit/e9e4732f1d6bc1f013cc8e3272a6f90798253fe6))

## [5.1.1](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.1.0...nanodash-5.1.1) (2026-06-24)

### Bug Fixes

* keep tooltip inline in inline-flow contexts ([13e6d44](https://github.com/knowledgepixels/nanodash/commit/13e6d44c970ff501ea1ed9809cfe6906271e6ca9))
* prevent cold-cache race that breaks the home page ([2c1d298](https://github.com/knowledgepixels/nanodash/commit/2c1d2987823e99ca7ec9a8adc2c2e0d84c9dc02f))

### General maintenance

* setting next snapshot version [skip ci] ([8ad7554](https://github.com/knowledgepixels/nanodash/commit/8ad75548fbd4b122e5f8c68c84d070b449e3419a))

### Refactoring

* read role labels from schema:name only in member/observer listings ([f31a0dd](https://github.com/knowledgepixels/nanodash/commit/f31a0dddfadfd0fdcc025f6bffd24293d9c3bb1a))
* read space role tier off the RoleInstantiation in member/observer listings ([998caf0](https://github.com/knowledgepixels/nanodash/commit/998caf0df4310320f6036810111b00abc1f747db)), closes [nanopub-query#125](https://github.com/knowledgepixels/nanopub-query/issues/125) [#127](https://github.com/knowledgepixels/nanodash/issues/127)

## [5.1.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-5.0.0...nanodash-5.1.0) (2026-06-23)

### Features

* drive view-displays tables by the view's query, ref-scope maintained ([a6c43f1](https://github.com/knowledgepixels/nanodash/commit/a6c43f110904b82ac2e01ad86870baa8f6a5b86f))
* position-column tooltip labels on view-displays tables ([7182433](https://github.com/knowledgepixels/nanodash/commit/718243319c010fd366ace2d3506ae78b8af5ca4f))

### Bug Fixes

* restore per-row deactivate action on view-displays tables ([272d0ef](https://github.com/knowledgepixels/nanodash/commit/272d0ef3763d8738a97222d9d5f88ab49d95770d))
* restore ref-scoped observers & non-approved lists (RDF4J BIND-in-UNION bug) ([020ccdb](https://github.com/knowledgepixels/nanodash/commit/020ccdbaec56a6e864936b88b62d8d91c4c5d734))

### Build and continuous integration

* **deps:** lock file maintenance ([01712b7](https://github.com/knowledgepixels/nanodash/commit/01712b787218c6d215c10cc68896622a32f43442))

### General maintenance

* Optimized Logging ([808bce0](https://github.com/knowledgepixels/nanodash/commit/808bce0be0eff860d129b98f6a397e8109da62b1))
* setting next snapshot version [skip ci] ([814d3e7](https://github.com/knowledgepixels/nanodash/commit/814d3e7c7e928871e5024a6c4692ed49b3b9384b))

### Style improvements

* full-color entry-level dropdown chevron at rest ([4c33b80](https://github.com/knowledgepixels/nanodash/commit/4c33b803fc67df3ca6408828c56f52519aa1eb7c)), closes [#0B73DA](https://github.com/knowledgepixels/nanodash/issues/0B73DA)

## [5.0.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.28.0...nanodash-5.0.0) (2026-06-19)

### ⚠ BREAKING CHANGES

* requires nanopub-query >= 1.16 and a re-ingested spaces
repo; not compatible with older query instances (mixed-fleet breakage).

Co-Authored-By: Claude Opus 4.8 <noreply@anthropic.com>

### Features

* "add..." actions on the About-page preset/view-display listings ([#302](https://github.com/knowledgepixels/nanodash/issues/302)) ([ada006d](https://github.com/knowledgepixels/nanodash/commit/ada006d7fd199155ea31edd3a771a50309d6a6ef))
* "displayed here" flag on view-displays tables for all entity types ([bd09676](https://github.com/knowledgepixels/nanodash/commit/bd096761ae3ebdc8f27da2b81fda3297de8266b4))
* "Pending Admins/Maintainers/Members" space view for unapproved role claims ([a3671b7](https://github.com/knowledgepixels/nanodash/commit/a3671b73cc61d7e9feaf6778899dd30d7001b918))
* `_noheader` column suffix to hide TabularView header labels ([d2a1e63](https://github.com/knowledgepixels/nanodash/commit/d2a1e63ccb56de7c6bf69351fac31f2b10b69b2c))
* account controls on own About tab; outline dropdown chevron ([19720f2](https://github.com/knowledgepixels/nanodash/commit/19720f2b26cc8e20b757361115b923b3634d77eb))
* add "^" explore link to /explore "Described in" entries + rename view ([5dbb1e0](https://github.com/knowledgepixels/nanodash/commit/5dbb1e08aadebd0e42499989710dabb17338b032))
* add "👥 Members" view to the space About tab ([56e8ef3](https://github.com/knowledgepixels/nanodash/commit/56e8ef3993d9d1b1a908e7f4a79f73fa1ff2beb3))
* add "Nothing found." marker to NanopubSetView ([1ff8314](https://github.com/knowledgepixels/nanodash/commit/1ff8314fb2c9f6f50fe57ce356166da77bbd1c69))
* add About tab to resource part pages ([8f7a856](https://github.com/knowledgepixels/nanodash/commit/8f7a856cf595ecabb443ba6cf69183149b967b98))
* add Assigned roles view to space About page; cleaner role/view-display queries ([#478](https://github.com/knowledgepixels/nanodash/issues/478)) ([0947361](https://github.com/knowledgepixels/nanodash/commit/0947361d5bc6855ef7fecd952f4013768cf3ec9a))
* add Content/Explore tabs to the standalone Explore page ([aa6b354](https://github.com/knowledgepixels/nanodash/commit/aa6b354cbc01a7c64a9a39d03dffbed38d76422c))
* add gen:EveryoneRole visibility sentinel; record view template ([d91479b](https://github.com/knowledgepixels/nanodash/commit/d91479bbd126ffc60a9e243ca7eed818bf0ef1dd))
* add Info section to the part About tab ([bf63fd7](https://github.com/knowledgepixels/nanodash/commit/bf63fd79cc400b84be12b2c6780645fcc35aa7bd))
* add nanopub "^" explore link to /explore view-display entries ([8b4b66b](https://github.com/knowledgepixels/nanodash/commit/8b4b66bb9a92a5abd42904ee111ab4655e07d4ef))
* add Observers view to space About tab; share stripe with Members ([0c54e73](https://github.com/knowledgepixels/nanodash/commit/0c54e7342ff89bed3b8c6994b68378993c809e3a))
* add standalone About pages for spaces, resources, and users ([#478](https://github.com/knowledgepixels/nanodash/issues/478)) ([f3991bd](https://github.com/knowledgepixels/nanodash/commit/f3991bdb77ae4bdbd18a189049e29d4b2d588780))
* add Sub-units section to space About page as list views ([e2ffc6d](https://github.com/knowledgepixels/nanodash/commit/e2ffc6d618c17ed333469654b02d204f22e2fe3a))
* annotate introductions keys with approval status + style in-cell emoji ([e5ae715](https://github.com/knowledgepixels/nanodash/commit/e5ae715160c19ec155266cf62eb7c95a78b8a484))
* apply view filters live as the user types ([f3bddb1](https://github.com/knowledgepixels/nanodash/commit/f3bddb1eaf0a7b57ad3842d6d426bf9564120d17))
* breadcrumb label splitting, dropdown styling, np-column tweaks ([77bb465](https://github.com/knowledgepixels/nanodash/commit/77bb465355d9ce2bfa0bafa7570430a64a1474fe))
* broaden post-publish refresh and add context-aware tab landing ([8c172e2](https://github.com/knowledgepixels/nanodash/commit/8c172e25e96b44f50d6e0950571038c18b181f6f))
* bump About-page view heads (gating + template fixes) and Sub-units icon ([e529596](https://github.com/knowledgepixels/nanodash/commit/e52959629ecc4bb6301e84137ae5f9f32e1bb8ef))
* claimants disambiguation as a collapsible inline notice ([8509829](https://github.com/knowledgepixels/nanodash/commit/8509829498d3251d7e39d2940b39e4d970fcb533))
* claimants overview + ref-pinned space pages (disambiguation) ([7c157c9](https://github.com/knowledgepixels/nanodash/commit/7c157c96b71273d3c815133f4f08167147bd7970))
* consistent italic "(nothing found)" empty state across query views ([ee73c5b](https://github.com/knowledgepixels/nanodash/commit/ee73c5b10f9c5a378c2607c4fa2a0beaed7a5aef))
* consolidate resource pages into Content/About/Explore/Raw tabs ([#478](https://github.com/knowledgepixels/nanodash/issues/478)) ([89808eb](https://github.com/knowledgepixels/nanodash/commit/89808eb71aedce675f103987b2222a319de408e8))
* consolidate the profile experience onto the user About page ([117c8e4](https://github.com/knowledgepixels/nanodash/commit/117c8e4a285ac1ba14d09016666b90d9c0ce509e))
* deactivate grid view mode for nanopub-set view (list only) ([72c8e6c](https://github.com/knowledgepixels/nanodash/commit/72c8e6c82c289316bc7c507aab0dfaf16dd93e06))
* disambiguation notice for spaces with conflicting refs ([a6413f5](https://github.com/knowledgepixels/nanodash/commit/a6413f55791c63e080f26879c4c6e18e3b88dd00))
* entry-action visibility + multiple/non-param mappings (magic-params phase 2) ([cbe1d24](https://github.com/knowledgepixels/nanodash/commit/cbe1d248cc61535ab8db19b27a0778109d600d50))
* expose Nanodash-Version response header ([5d7f083](https://github.com/knowledgepixels/nanodash/commit/5d7f083e9b1efff2438b4ff7b3741e780eac7417))
* gate render-path view displays by admin/maintainer/affected user ([#302](https://github.com/knowledgepixels/nanodash/issues/302)) ([bcc02f2](https://github.com/knowledgepixels/nanodash/commit/bcc02f2a3a5dd9e79c0a1de1812ae7c84fb312d4))
* gate view action buttons by role via gen:isVisibleTo on action nodes ([ecda3df](https://github.com/knowledgepixels/nanodash/commit/ecda3df99518bc8f55c8f3e8d1a2e1f52dde23b8))
* group About-tab listings into titled sections; preset view to v5 (6/12 wide) ([763d223](https://github.com/knowledgepixels/nanodash/commit/763d2239bb5114f9bc8bc8d2678f1f7effd0b4e9))
* group rec/intro + presets/view-displays into shared stripes; rec icon 👋→👉 ([c0eeedf](https://github.com/knowledgepixels/nanodash/commit/c0eeedf7b7818f587bd8e4c4a53ba34722ced980))
* hard-code recommended actions into the "This is you" box ([f373fd3](https://github.com/knowledgepixels/nanodash/commit/f373fd3d6a0209dc7beed368aeb12ea931baafc6))
* harden latest-view resolution in view-display queries ([#302](https://github.com/knowledgepixels/nanodash/issues/302)) ([b439e7e](https://github.com/knowledgepixels/nanodash/commit/b439e7e319addd0dba7890aa3860860adf66d10b))
* hide result filter textfield when all rows fit on the first page ([737989b](https://github.com/knowledgepixels/nanodash/commit/737989b3ad761601f22e926c9ec281ba301aa811))
* introductions/recommendations as views + ListView render fixes ([eab57b3](https://github.com/knowledgepixels/nanodash/commit/eab57b38eef1af696e7949fc793a4a1103ba8e8d))
* latest-version view listing and collapsed view chains on About pages ([c168e77](https://github.com/knowledgepixels/nanodash/commit/c168e77e9039f6b95c98167665de26a91eeb6e61))
* merge account + signing-key into a highlighted "This is you" header box ([4b68076](https://github.com/knowledgepixels/nanodash/commit/4b68076af7f9e3513355b537c471aa108dff3740))
* move view + entry actions into dropdown menus ([8830704](https://github.com/knowledgepixels/nanodash/commit/8830704a1b9645346cacbcb459b5a370c5530c6f))
* part About add-view-display action targets the owning resource ([5c03729](https://github.com/knowledgepixels/nanodash/commit/5c037298e8c47f495c05125b29363543886ab945))
* part-page presets/view-displays target the owning maintained resource ([01a822a](https://github.com/knowledgepixels/nanodash/commit/01a822a8be35e413426f2a6ea58c82bf107c2fa9))
* per-row deactivate action in View-displays view; fix meta-view menu ([57c9da5](https://github.com/knowledgepixels/nanodash/commit/57c9da5dcd12514cd71f2d3f196619c472ff35a2))
* per-type "add preset" templates (type-filtered preset choice) ([bc2ff6e](https://github.com/knowledgepixels/nanodash/commit/bc2ff6ee1b3721a0b14a0157a1250bf2bd59b20d))
* per-type "add view display" templates via listing views ([23d88ca](https://github.com/knowledgepixels/nanodash/commit/23d88ca602f1567451fe082448d6a906ae0fd2a8))
* point preset-assignments view to v6 with per-row deactivate action ([d1637d8](https://github.com/knowledgepixels/nanodash/commit/d1637d81789c6de2a7c62171f0676b276f37e684))
* point preset-assignments view to v9 with active-only listing ([2cdd7e8](https://github.com/knowledgepixels/nanodash/commit/2cdd7e8c2906883823eca8ab4d37261c419d689d))
* point space listing at ref-aware get-spaces (v3) ([48b9e64](https://github.com/knowledgepixels/nanodash/commit/48b9e6417bb2d6598ba4894efcd0edbf0c87e4e3))
* point space-roles view to v11 with renamed built-in admin role ([c1c6c5b](https://github.com/knowledgepixels/nanodash/commit/c1c6c5b3f1825e4ca1228b8464b26fdfb5e899fa))
* point space-roles view to v13 with tier column and 6/12 width ([48b6e94](https://github.com/knowledgepixels/nanodash/commit/48b6e94edb5e3e54ca72c92aed08ad539718bb01))
* point space-roles view to v14 with width and add-role/add-user actions ([d1fc125](https://github.com/knowledgepixels/nanodash/commit/d1fc1259706dd369cc6bb521304f6867cdc49be6))
* point space-roles view to v17 (preset marking from materialized attachment) ([754ead7](https://github.com/knowledgepixels/nanodash/commit/754ead714e177293c0b72882003033c0c4bb045f))
* pre-fill sub-resource namespace from a Space context in view result-actions ([b616e17](https://github.com/knowledgepixels/nanodash/commit/b616e17faf7499ea7a27659baa146c1cd14f7def))
* prominent "Create Introduction" button in the account box ([59b4755](https://github.com/knowledgepixels/nanodash/commit/59b47558d6cb8b5b22b72518ddf7df98ea3b323b))
* promote view actions to call-to-action buttons in empty tables ([424aefa](https://github.com/knowledgepixels/nanodash/commit/424aefa73eda784463d1e34a4fb304f12732ea0a))
* re-query a page's views on a genuine browser reload ([1ce51e0](https://github.com/knowledgepixels/nanodash/commit/1ce51e049e531da13a21a056d26bb0f3fb1ae999))
* ref-aware get-spaces (v3) + ref-keyed space repository (stage 1) ([04a9d58](https://github.com/knowledgepixels/nanodash/commit/04a9d58b9e1747c8826859f825dfe77627b51cb4))
* ref-scope observer/non-approved queries for space aliases ([6786f73](https://github.com/knowledgepixels/nanodash/commit/6786f73e7e35dbcdc5b16b984fdbff413e62c989))
* ref-scope the Assigned presets table ([#122](https://github.com/knowledgepixels/nanodash/issues/122) / [#302](https://github.com/knowledgepixels/nanodash/issues/302)) ([ec19284](https://github.com/knowledgepixels/nanodash/commit/ec1928456c9fadd47ee32a1fd88e74c2c9807e2e))
* ref-scope the four About-tab listing views (members, roles, sub-spaces, maintained) ([c629e5b](https://github.com/knowledgepixels/nanodash/commit/c629e5b2b7491ca21b1ada980e76251b40728aec))
* ref-scope view action visibility to the pinned ref ([693bfb0](https://github.com/knowledgepixels/nanodash/commit/693bfb047d058374e297db81b4bdfe7c80c880ef))
* ref-scope view displays (About listing + Content rendering) ([4eef2b4](https://github.com/knowledgepixels/nanodash/commit/4eef2b4216081a5931b6471ca6f690db14bfbf06))
* ref-scoped admin pubkey hashes (stage 2 slice) ([aa24932](https://github.com/knowledgepixels/nanodash/commit/aa24932532f47bf09fa3f69b0951f6381a7d3c6c))
* ref-scoped roles + flagged ref-scoped members (stage 2 slices) ([fb12916](https://github.com/knowledgepixels/nanodash/commit/fb12916f0a5a144ff3855e0efc25bfc2a0e90465))
* ref-scoped space admins query (stage 2 slice) ([a0d96f1](https://github.com/knowledgepixels/nanodash/commit/a0d96f1c7893da57efe499aa9f8eccb614517a86))
* refine recommended-action wording in the account box ([b706207](https://github.com/knowledgepixels/nanodash/commit/b70620709ac3ede33b5747b07eb9bd53a87f80fd))
* remove "🧩 Has parts" view from /explore ([86ee6dd](https://github.com/knowledgepixels/nanodash/commit/86ee6ddaf2e9015c8157fbad869d76ace2675a74))
* remove the dropdown menu next to the space identifier ([39eb001](https://github.com/knowledgepixels/nanodash/commit/39eb001d9954b54e6d8f9a96fb8e2a19fd0e20f6))
* render /explore "Described in" as a NanopubSetView ([2bc87f2](https://github.com/knowledgepixels/nanodash/commit/2bc87f283cd8f0534f15b437fead50f2485873eb))
* render /explore "Described in" as a view display + list empty-state note ([3337ee0](https://github.com/knowledgepixels/nanodash/commit/3337ee0f80bc5cfd8758f88f18207f83ff7e1168))
* render /queries panel as a proper ResourceView with dropdown menu ([6df2eca](https://github.com/knowledgepixels/nanodash/commit/6df2ecae80d5f0e23bdc5d18a58c5796e4accf8e))
* render /references as a proper view display ([babb607](https://github.com/knowledgepixels/nanodash/commit/babb60753066b69c85f9e5d2bfb9f0b329da5a55))
* render /spaces as a single sortable All Spaces table ([59b029a](https://github.com/knowledgepixels/nanodash/commit/59b029ab3c6ff036af6dba247bc97a3a336d15b0))
* render /userlist Human/Software/Non-Approved lists as item-list views ([b07e5c9](https://github.com/knowledgepixels/nanodash/commit/b07e5c9a69b73003f73b8965d0cadfcd2ccd1545))
* render About/Explore tabs instantly, loading content lazily when uncached ([9ef0f0f](https://github.com/knowledgepixels/nanodash/commit/9ef0f0fcce302e0143388d8f3e94c513f84071ef))
* render preset-supplied views and list them on About pages ([#302](https://github.com/knowledgepixels/nanodash/issues/302)) ([0d9f8c7](https://github.com/knowledgepixels/nanodash/commit/0d9f8c752793bd686905610d5a0b7b60b48fdb52))
* render remaining /explore lists as view displays ([d0d5921](https://github.com/knowledgepixels/nanodash/commit/d0d59212e8fbe64ea15098742939f12592a93b7d))
* render space "Assigned roles" as a table with user counts ([7467914](https://github.com/knowledgepixels/nanodash/commit/7467914f4f5654ef60eeff0bd147fe2a2bb7d3a9))
* render space Assigned-roles as a list view with role actions ([8b0e6bf](https://github.com/knowledgepixels/nanodash/commit/8b0e6bfcc976a3fb5a490e7a43af8b7ffc9e94c2))
* render view result actions on resource-less listings (e.g. /spaces) ([#478](https://github.com/knowledgepixels/nanodash/issues/478)) ([4ffb663](https://github.com/knowledgepixels/nanodash/commit/4ffb663cfa54ebbd0c89831d9a3ad82f20688c08))
* replace copy-link alert with a transient top toast ([c5ed56e](https://github.com/knowledgepixels/nanodash/commit/c5ed56e744e6ac58cb7e9e9bcc6d6cb9ef175f6a))
* replace copy-link icon with a borderless "copy" dropdown ([2134a70](https://github.com/knowledgepixels/nanodash/commit/2134a70956b7b3f19862bcea49fd0a2b1288e002))
* require nanopub-query 1.16+ ref-scoped spaces backbone ([02d5caa](https://github.com/knowledgepixels/nanodash/commit/02d5caa940ad0e5ab6fd794271b55f002cbc6ba0))
* resolve latest view versions in get-view-displays query ([#302](https://github.com/knowledgepixels/nanodash/issues/302)) ([9d81e2a](https://github.com/knowledgepixels/nanodash/commit/9d81e2af6b40cd27f088ac65d3978c2e7360f9d5))
* restyle dropdown menus and open them leftward ([f75ca2b](https://github.com/knowledgepixels/nanodash/commit/f75ca2b2717228048b18e867d77409370cd0002d))
* role-tier model + gen:isVisibleTo view-display visibility filter ([f10bc9f](https://github.com/knowledgepixels/nanodash/commit/f10bc9fe94a3ac488c6e247231ea9032ba19c62c))
* serve stale view resolutions while re-resolving in the background ([e44adc4](https://github.com/knowledgepixels/nanodash/commit/e44adc43210040453c1087ec37198ca7b4f38a79))
* session-bound "magic" query parameters (binding infra) ([34eca15](https://github.com/knowledgepixels/nanodash/commit/34eca152d6869c9bbbc4e56d9b2ef74df0c0192e))
* show all templates on Publish page as a single sortable table ([6aa2521](https://github.com/knowledgepixels/nanodash/commit/6aa25212e584d016fd56503b9eab67f192b1bbcd))
* show dates as friendly relative times ("10 minutes ago") ([e881146](https://github.com/knowledgepixels/nanodash/commit/e88114680a3f340bc042013b4d2fc2c104c4009a))
* show only References on the resource Explore tab ([230f613](https://github.com/knowledgepixels/nanodash/commit/230f61323a628419b194ba02b65e190351e62f30))
* show signing key in Account section of own About tab ([a35fc31](https://github.com/knowledgepixels/nanodash/commit/a35fc311c5370840d5422480d706615bcde74b8b))
* show un-introduced observers with a warning flag (stage 2) ([1c907fb](https://github.com/knowledgepixels/nanodash/commit/1c907fb3deb8604b403f4d110cebed566f3b6041))
* slim down Space page header/content; tab + copy-icon styling ([11bb518](https://github.com/knowledgepixels/nanodash/commit/11bb518a4cda2097b15579e749fbfb22170d1703))
* source admin pubkey hashes from spaces-repo state graph ([060d2a4](https://github.com/knowledgepixels/nanodash/commit/060d2a4f04c750af9a8333a80dde2770d811c464))
* source GET_SPACES from spaces repo ([77454a6](https://github.com/knowledgepixels/nanodash/commit/77454a62a6ff7e74efd21b8bcc2ed265484409a4))
* source maintained resources from spaces repo ([28ac65a](https://github.com/knowledgepixels/nanodash/commit/28ac65a16266c01cac29215ef81c6bf387679d50))
* source space admins/members/roles/pubkey-hashes from published grlc queries ([0354b3e](https://github.com/knowledgepixels/nanodash/commit/0354b3eb956ca0418950f55f00505adbdd3145c8))
* source space admins/members/roles/sub-spaces from nanopub-query spaces repo ([637f171](https://github.com/knowledgepixels/nanodash/commit/637f171b2dac3f8169fab6769481eb3a4b10c7f0))
* source spaces, sub-space links and maintained resources from published grlc queries ([f3d799e](https://github.com/knowledgepixels/nanodash/commit/f3d799e1075a0a35cabe04da317ac18d99d999d3))
* source user/admin pubkey-hash expansion from spaces repo ([ddda26d](https://github.com/knowledgepixels/nanodash/commit/ddda26da3a83a4718db8eee27d4882bf75537041))
* surface ref-aware space/maintained Info views on Content + About tabs ([c9c18c5](https://github.com/knowledgepixels/nanodash/commit/c9c18c517e6964cba1d1af2c238286635177fea4))
* treat a leading symbol/emoji in action labels as the entry icon ([240df3d](https://github.com/knowledgepixels/nanodash/commit/240df3d33ca4dc7e5df290851ab56bffa614ec03))
* underline About-section h3 headers and shrink h4-h6 to 11pt ([f3a2218](https://github.com/knowledgepixels/nanodash/commit/f3a2218b46b64e87200c5358def191e5128798d9)), closes [#bdbdbd](https://github.com/knowledgepixels/nanodash/issues/bdbdbd)
* unify post-publish message into title bar + always-on intro nudge ([0b01014](https://github.com/knowledgepixels/nanodash/commit/0b01014e44e6b34798be9aef997f78ac6a5be80f))
* user About page views (introductions, profile) + alpha table stripes ([#478](https://github.com/knowledgepixels/nanodash/issues/478)) ([825da0b](https://github.com/knowledgepixels/nanodash/commit/825da0baa8d389b7383b4455e09fc4d46cd4550c))
* view-styled intro companion on own About tab; drop retract view action ([32d9bfe](https://github.com/knowledgepixels/nanodash/commit/32d9bfed2715d11e6b4d9a41014f602044a086b6))

### Dependency updates

* **core-deps:** update org.json:json dependency to v20260522 ([77e002f](https://github.com/knowledgepixels/nanodash/commit/77e002f9bbec0d427ef4323943cdaf4416de8026))
* **deps:** update dependency maven to v3.9.16 ([913f4b5](https://github.com/knowledgepixels/nanodash/commit/913f4b584e19140d686857092c5a5b22c5d6a8d2))
* **deps:** update release dependencies to latest version ([5556185](https://github.com/knowledgepixels/nanodash/commit/5556185a4ab9df322944c676ddf0575e2355b983))

### Bug Fixes

* align NanopubSetView first-card gap with list views (8px) ([16c1e2c](https://github.com/knowledgepixels/nanodash/commit/16c1e2cca4a2c46aa6f6496483acc2c01b405549))
* apply same GRAPH/OPTIONAL fix to role-loading query ([28eb998](https://github.com/knowledgepixels/nanodash/commit/28eb9986dfb87f213abee369829ae24537c3946a))
* correct appliesToInstancesOf on user/maintained view-displays views ([2e13ccb](https://github.com/knowledgepixels/nanodash/commit/2e13ccb721e0d1d394ef74962440dc945cdaeaec))
* default spaces-repo SPARQL to query.nanodash.net ([fe99e16](https://github.com/knowledgepixels/nanodash/commit/fe99e169217a2a5238e99afe6756ad46c4fecf1f))
* define nanopub graph background as alpha so it stays visible on stripe ([#478](https://github.com/knowledgepixels/nanodash/issues/478)) ([bbcb400](https://github.com/knowledgepixels/nanodash/commit/bbcb400b88b5d9244caa11bf199b26d9920b072d)), closes [#F3F6F9](https://github.com/knowledgepixels/nanodash/issues/F3F6F9) [#F3F6F9](https://github.com/knowledgepixels/nanodash/issues/F3F6F9)
* ensure resources are loaded in findResourcesBySpace ([64812fa](https://github.com/knowledgepixels/nanodash/commit/64812fa52eded8099a09f80edf09b13abd2ecc37))
* fill magic params and generic service URLs in "Open in Yasgui" link ([#482](https://github.com/knowledgepixels/nanodash/issues/482)) ([29c5650](https://github.com/knowledgepixels/nanodash/commit/29c56505463a54a79de2b9347ea53e81f00e6723))
* gate member RIs by role-predicate match, not by signer being admin ([6fa5170](https://github.com/knowledgepixels/nanodash/commit/6fa517030dd40601078144b86650b5a74f9bbd9b))
* gate observer/non-approved invalidations on same pubkey ([#487](https://github.com/knowledgepixels/nanodash/issues/487)) ([2b4ad33](https://github.com/knowledgepixels/nanodash/commit/2b4ad33392c1a59f15f6877c6971f554706ac96e)), closes [#112](https://github.com/knowledgepixels/nanodash/issues/112)
* gate preset & view-display actions on About panels ([a980214](https://github.com/knowledgepixels/nanodash/commit/a9802147daf29cf72ee2d5f05ede4e01c3a0becc))
* gate remaining core-query invalidations on same pubkey ([#487](https://github.com/knowledgepixels/nanodash/issues/487)) ([6d8dfcd](https://github.com/knowledgepixels/nanodash/commit/6d8dfcdaf0722f2044f939febafc7e578ccc277d)), closes [#112](https://github.com/knowledgepixels/nanodash/issues/112)
* honor postpub-redirect-url on preview→publish flow ([60f4a79](https://github.com/knowledgepixels/nanodash/commit/60f4a79ccdea0cb0f015165e9c22071ad58b4f12))
* keep assigned presets and view displays in one shared stripe ([0ca24ce](https://github.com/knowledgepixels/nanodash/commit/0ca24ce4e10b7ef2077074460ea2e3e2f4a44413))
* keep copy dropdown collapsed next to inline alternative IDs ([a171543](https://github.com/knowledgepixels/nanodash/commit/a171543f168316ad3bd286c7dc9a87b0871bc9a1))
* label admin role assignments by schema:name in Members view ([97b52ae](https://github.com/knowledgepixels/nanodash/commit/97b52aeeb002aeccd59bf0758743c19d73531794))
* match Create Introduction button height to logout ([efd41d0](https://github.com/knowledgepixels/nanodash/commit/efd41d0be212b03387ddef3e75e47873915cf433))
* move namespace OPTIONAL outside GRAPH wrapper ([0ab2006](https://github.com/knowledgepixels/nanodash/commit/0ab200631cab6bf999d72878282e904b9f59bed8))
* observers query returns only the latest nanopub per role ([9871e32](https://github.com/knowledgepixels/nanodash/commit/9871e32b6b2ee5a87494f867ecf85cb03aa207e1))
* only forward to part page when resource actually qualifies as a part ([18608d4](https://github.com/knowledgepixels/nanodash/commit/18608d4d8d174e09dd6c058e7b5d95b59ec6c8ee))
* pack an action's query mappings into one whitespace-separated literal ([f5d4211](https://github.com/knowledgepixels/nanodash/commit/f5d42119f38da95862c7650dba2ebe4feed30fc8))
* pin observer role label to the space's assigned role ([7f2923a](https://github.com/knowledgepixels/nanodash/commit/7f2923a0ee6266080167ae253bb096fabfe041e4))
* place preset-supplied views by their own targeting ([#302](https://github.com/knowledgepixels/nanodash/issues/302)) ([471bf0a](https://github.com/knowledgepixels/nanodash/commit/471bf0af92caa85ec2e40c3b46952673391d951a))
* point Observers view at space-assigned-roles-only query ([ac08067](https://github.com/knowledgepixels/nanodash/commit/ac0806740106f6addcca6aa4869b8cb71ed61555))
* reduce gap above first card in NanopubSetView (list mode) ([5819c51](https://github.com/knowledgepixels/nanodash/commit/5819c514c0ca2e30371a1bfee743b0312b9fae60))
* remove view-selector bottom padding in NanopubSetView header ([26ec817](https://github.com/knowledgepixels/nanodash/commit/26ec817a0d5b276fcd99ab3588e190d4006bdd0d))
* render in-cell result-table emoji monochrome without blue tint ([c2906e8](https://github.com/knowledgepixels/nanodash/commit/c2906e89d9ba018569f42087c48acf32c29d0c09))
* repair malformed get-view-displays nanopub (double-slash op IRI) ([6f194d1](https://github.com/knowledgepixels/nanodash/commit/6f194d10cfb570a13d1420f8f8aeaf29457cb74d))
* route entitlement to bare accessors when no ref is pinned ([eb7ba5e](https://github.com/knowledgepixels/nanodash/commit/eb7ba5ef86c1b097ee90888b87672dfa75a4ff9b))
* sanitize PlainParagraph content; tidy title-less paragraph layout ([af42755](https://github.com/knowledgepixels/nanodash/commit/af42755adeb2dc6252bcb4cc7453d998dff1812a))
* seed appended repetition-group fields when deriving (empty key-declaration bug) ([e576417](https://github.com/knowledgepixels/nanodash/commit/e5764170e89cdf3eb7c03c936e4f0ed4c0fb84a2)), closes [#271](https://github.com/knowledgepixels/nanodash/issues/271)
* show one concise breadcrumb crumb per path level ([8d47b06](https://github.com/knowledgepixels/nanodash/commit/8d47b0613ecdfa3679d1496d7ea405b0b655bb4a))
* skip IRI creation for empty creator in TemplateItem ([#485](https://github.com/knowledgepixels/nanodash/issues/485)) ([315465a](https://github.com/knowledgepixels/nanodash/commit/315465aaac00637fe3490be2d93d41b8d2f24d89))
* sort spaces by label within each type panel on the spaces list ([63dadcc](https://github.com/knowledgepixels/nanodash/commit/63dadcc7ce87874094377dc497e450f705c6f046))
* source members from extraction graph with client-side admin gate ([ae71432](https://github.com/knowledgepixels/nanodash/commit/ae71432d3dfbeb64b9ed079f7347173d3e687f4c))
* strip spaces prefix for sub-space add-action pre-fill ([03c8f85](https://github.com/knowledgepixels/nanodash/commit/03c8f85ae94749d482e033b7312ec7b0a26d0bbe))
* surface root nanopub placeholder as "this nanopublication" in supersede ([65b0c84](https://github.com/knowledgepixels/nanodash/commit/65b0c8452db55d94854a3249affe7fdac5822f5b))
* tighten "Nothing found." spacing in NanopubSetView empty state ([119f224](https://github.com/knowledgepixels/nanodash/commit/119f224855085d31cdd549de2a974cf3be68827a))
* tighten margin around "Nothing found." note ([c7e041c](https://github.com/knowledgepixels/nanodash/commit/c7e041ce9b994cba1ce262faed018caed6e2ba44))
* treat "void" action-field sentinel as not-set in View parsing ([820f44e](https://github.com/knowledgepixels/nanodash/commit/820f44e25d710ff93011c9af3e0b9859ca109979))
* update view-displays-view nanopub reference ([#478](https://github.com/knowledgepixels/nanodash/issues/478)) ([c194b9b](https://github.com/knowledgepixels/nanodash/commit/c194b9bf9427c3d38aa2bbdc92d3d7e92b460255))

### Documentation

* add presets design document ([#302](https://github.com/knowledgepixels/nanodash/issues/302)) ([1a9cec6](https://github.com/knowledgepixels/nanodash/commit/1a9cec67ca8799c64efaaece8b3a05423d54b27a))
* add role-specific-views design note ([2ab36e8](https://github.com/knowledgepixels/nanodash/commit/2ab36e873725d14feaca54d4b1d7d22559cd5fc5))
* add space-ref identity design doc (IRI + root-definition NPID) ([e99afc7](https://github.com/knowledgepixels/nanodash/commit/e99afc7924e8e923b3cc2c0854bde4f35d888bff))
* bring space-ref-identity doc up to date with shipped Stage 2 ([0a04c04](https://github.com/knowledgepixels/nanodash/commit/0a04c0427f3683fb7c6cb190e7fb6f39c0fd9a24))
* consolidate doc/ into docs/; add status headers and index ([c96c6c1](https://github.com/knowledgepixels/nanodash/commit/c96c6c1278f34349559638497cc0742143423893))
* design note for session-bound ("magic") query parameters ([e5a82d3](https://github.com/knowledgepixels/nanodash/commit/e5a82d3d3813abf75e2c822579c13a9a6d3e938a))
* drop vestigial server-side enforcement; mark role-specific-views done ([503a073](https://github.com/knowledgepixels/nanodash/commit/503a073555e61a9764bfafcee2eec5dc6db35f8e))
* mark magic-query-params complete; trim dropped/stale detail ([f6271fc](https://github.com/knowledgepixels/nanodash/commit/f6271fceb983e2196d23e9419dfd9a0a188b4d14))
* mark magic-query-params Implemented in the docs index ([d3c6f20](https://github.com/knowledgepixels/nanodash/commit/d3c6f20884361c9a44094bac9acab5b296afdfc7))
* mark presets Implemented; resolve the doc's open questions ([73a4d0f](https://github.com/knowledgepixels/nanodash/commit/73a4d0fe199799e5fe1acfac833ea349aa6146c8))
* note how to pin nanodash to a single query instance ([1aafa5d](https://github.com/knowledgepixels/nanodash/commit/1aafa5d842786534aea98676511771bbf57ede73))
* phase-3 design (introductions as views) + CURRENTUSER magic param ([acef7f7](https://github.com/knowledgepixels/nanodash/commit/acef7f7991d08593066bf1698e0cc8347ada2011))
* record the preset/view-display action-leak fix ([4809936](https://github.com/knowledgepixels/nanodash/commit/480993615d533ec394149eee80fc4a9b8bb724fe))
* record view-displays-view fork merge + current view heads ([c00a307](https://github.com/knowledgepixels/nanodash/commit/c00a307f97425bf0a70f1d7f07f02fd8e9332c7b))

### Performance improvements

* run-once view resolution in get-view-displays query ([#302](https://github.com/knowledgepixels/nanodash/issues/302)) ([b2b6b6d](https://github.com/knowledgepixels/nanodash/commit/b2b6b6da1a21f7abe9f8657bab31036fbeb740bf))

### Tests

* **deps:** update junit-framework monorepo to v6.1.0 ([54a797f](https://github.com/knowledgepixels/nanodash/commit/54a797f42a061f182975bd5838fb39f50ff8c501))
* make MagicQueryParamsTest robust to leaked Wicket sessions ([dbba567](https://github.com/knowledgepixels/nanodash/commit/dbba567c9feab04ac1cc9ca626482acc06119990))
* remove PubkeyItemTest for the deleted PubkeyItem component ([8af51b1](https://github.com/knowledgepixels/nanodash/commit/8af51b136d46e1eff4ead1cc7e7f15ca129f722e))
* verify Create + Retract introduction action form-fills ([a12be5e](https://github.com/knowledgepixels/nanodash/commit/a12be5eba1985b6e905e01857033f9c7a7e61d77))

### Build and continuous integration

* **deps:** update jacoco-maven-plugin to v0.8.15 ([66b704b](https://github.com/knowledgepixels/nanodash/commit/66b704b80a3768e85ba8991885c01316c71d92d2))
* **deps:** update maven-compiler-plugin to v3.15.0 ([a8aff6c](https://github.com/knowledgepixels/nanodash/commit/a8aff6c397104da15d2413b3ed1a50d540629234))
* **deps:** update maven-dependency-plugin to v3.11.0 ([758e3c1](https://github.com/knowledgepixels/nanodash/commit/758e3c117c1153c75fbb3cac264feab89f87d512))

### General maintenance

* delete unused PubkeyItem component ([4137d86](https://github.com/knowledgepixels/nanodash/commit/4137d86b4ea5a6e5343cb54290e55a2f8d057696))
* **dev:** raise Jetty form and response-header size limits ([bb9a8cb](https://github.com/knowledgepixels/nanodash/commit/bb9a8cba390ed62b95e1ebb2ee56bf88758d98f1))
* drop dead grlc query constants and rewire MaintainedResource panel ([48e8363](https://github.com/knowledgepixels/nanodash/commit/48e8363a9b7aeae62f931c451a9c2a5bca8d27c3))
* drop deprecated GET_PINNED_TEMPLATES/GET_PINNED_QUERIES paths ([f34ad76](https://github.com/knowledgepixels/nanodash/commit/f34ad76ff3287b6dcecb924727e13c7571ddc3b3))
* ignore /tmp folder ([7f64593](https://github.com/knowledgepixels/nanodash/commit/7f64593d8fb76d691bbf33b6a3048be6b6ecd533))
* log spaces-repo refresh stats for debugging ([506841c](https://github.com/knowledgepixels/nanodash/commit/506841cef19d65af14e46b9c2e7b84f83cc7f67d))
* Optimized Logging ([0f62815](https://github.com/knowledgepixels/nanodash/commit/0f62815542105a7dc6efb0473e70f2bfc9030ebc))
* point GET_SPACE_ROLES at the roleType-returning query republish ([1d0c376](https://github.com/knowledgepixels/nanodash/commit/1d0c376663c7d2e152cc56f01fe5a879d9aee463))
* remove Space pinned-resources feature ([d9c9476](https://github.com/knowledgepixels/nanodash/commit/d9c94763019755fbb90e8a55c4da3fca0998c627))
* run tests headless to suppress the browser-open side effect ([6bca996](https://github.com/knowledgepixels/nanodash/commit/6bca9965063b6b7b13c04d1697c4254495c81576))
* setting next snapshot version [skip ci] ([0aba8bd](https://github.com/knowledgepixels/nanodash/commit/0aba8bddfd9e6414a1c7a2a123c1e94e52702bd2))
* TODO-mark all programmatically-built SPARQL for grlc migration ([3f76d1d](https://github.com/knowledgepixels/nanodash/commit/3f76d1d2d4e76c8ac23f32bbc6925e729e0f45b1))

### Style improvements

* prefix "add view display" action label with ➕ ([fa91670](https://github.com/knowledgepixels/nanodash/commit/fa9167090da2b56544009a4cd7929cbeabc76ca6))
* remove margin-top of details summary ([9d65026](https://github.com/knowledgepixels/nanodash/commit/9d650263046e6a0b5338ec1b4b7234da69f3aa55))
* render "^" source-nanopub carets blue-ish instead of gray ([7028472](https://github.com/knowledgepixels/nanodash/commit/702847267ecdf28fa9946e3d16e98077c9d5a9af)), closes [#0B73DA](https://github.com/knowledgepixels/nanodash/issues/0B73DA)

### Refactoring

* bump nanopub to 1.90.0 and drop placeholder/expansion code it now provides ([334ccb4](https://github.com/knowledgepixels/nanodash/commit/334ccb413e222007e8d01919219bd4351fdb82d0))
* collapse per-repo cache + push view-display admin gate server-side ([e68ff10](https://github.com/knowledgepixels/nanodash/commit/e68ff10df71c94f51f8a5f53ae10d01860b8f934))
* drop dormant client-side user_pubkey/admin_pubkey view-query expansion ([8a88ffb](https://github.com/knowledgepixels/nanodash/commit/8a88ffb6ddb4c69b9b99ea7decb6c42fa0cb2437))
* extend nanopub-java QueryTemplate, drop duplicated GrlcQuery parsing ([6306697](https://github.com/knowledgepixels/nanodash/commit/6306697f16cd57a5b3fbd0ccbc187d97356142aa))
* route spaces-repo SPARQL through main query URL again ([4a3fa3e](https://github.com/knowledgepixels/nanodash/commit/4a3fa3e5578e9a81728d0e6c78d9eb0ba54928e0))

## [4.28.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.27.1...nanodash-4.28.0) (2026-05-13)

### Features

* auto-update StatusLine until newly-published nanopub is verified ([b1a5b16](https://github.com/knowledgepixels/nanodash/commit/b1a5b16a3a3524e9cf36a1fc33b112e817f1cb21))
* validate main registry/query URLs against library instance list ([2c2d08f](https://github.com/knowledgepixels/nanodash/commit/2c2d08fdc4876d208df545edbcf22f7a079db17c))

### General maintenance

* setting next snapshot version [skip ci] ([3f25218](https://github.com/knowledgepixels/nanodash/commit/3f2521841e72c61d6f212fda09ffcf8583e5b644))

## [4.27.1](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.27.0...nanodash-4.27.1) (2026-05-12)

### Bug Fixes

* don't reseed shared component model from URL param on repetition ([e0269b3](https://github.com/knowledgepixels/nanodash/commit/e0269b3ce86c2357509570df9a84249349acfbfa))
* restore F5 form-state preservation by replacing singleton fields with LDMs ([f6fde0f](https://github.com/knowledgepixels/nanodash/commit/f6fde0f9b17636b740d7fc31d0257c832828a664)), closes [#401](https://github.com/knowledgepixels/nanodash/issues/401) [#401](https://github.com/knowledgepixels/nanodash/issues/401)

### Tests

* guard [#456](https://github.com/knowledgepixels/nanodash/issues/456) against re-introducing ONE_PASS_RENDER or direct singleton fields ([9abc490](https://github.com/knowledgepixels/nanodash/commit/9abc490939da22626684b4e15b1c54bc067f49f7))

### General maintenance

* bump jackson-dataformat-yaml to 3.1.3 ([42f6d88](https://github.com/knowledgepixels/nanodash/commit/42f6d88b623ba5e14c4820e3ac393edef37a531d))
* bump junit-jupiter to 6.0.3 ([fd899f1](https://github.com/knowledgepixels/nanodash/commit/fd899f17793adc80f7679442db0d70c29db77b1b))
* bump maven-dependency-plugin to 3.10.0 ([e4cf916](https://github.com/knowledgepixels/nanodash/commit/e4cf9166defaca61413c6c2104c21faf79f86b1b))
* bump maven-surefire-plugin to 3.5.5 ([03b2850](https://github.com/knowledgepixels/nanodash/commit/03b28505055a9dad596d6d1c0f68dccf3c33740a))
* bump maven-war-plugin to 3.5.1 ([1a80b2e](https://github.com/knowledgepixels/nanodash/commit/1a80b2ecbe205e4c6fe82529152a062db2eea483))
* bump nanopub library to 1.88.0 ([0e0eaa6](https://github.com/knowledgepixels/nanodash/commit/0e0eaa6e23a5721066ca1421e17cc835f5c4159a))
* setting next snapshot version [skip ci] ([97b051e](https://github.com/knowledgepixels/nanodash/commit/97b051e87d28146df76d12baa83b0468579f21a4))

## [4.27.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.26.0...nanodash-4.27.0) (2026-05-05)

### Features

* support RootNanopubPlaceholder in templates ([d4e336f](https://github.com/knowledgepixels/nanodash/commit/d4e336f20e0cedee20f8d1018e7997bac922a3ca)), closes [#452](https://github.com/knowledgepixels/nanodash/issues/452)

### Bug Fixes

* clear rawInput when removing repetition groups ([a0579a7](https://github.com/knowledgepixels/nanodash/commit/a0579a70cc2bae373e2ceef7d84f2549e718330f)), closes [#445](https://github.com/knowledgepixels/nanodash/issues/445)
* don't label fillSource URIs as "this nanopublication" ([4924a7a](https://github.com/knowledgepixels/nanodash/commit/4924a7a2fa67078d66d78ee4e9f7c2f036fd0603))
* inherit license from superseded/derived nanopub ([0a2afbb](https://github.com/knowledgepixels/nanodash/commit/0a2afbb052199afb163af9f2aec083962e3cf1c5))
* pin session locale to en_US ([787d7c1](https://github.com/knowledgepixels/nanodash/commit/787d7c1cac422d0f172f42896bffbd9125cf6608))
* recognize RootNanopubPlaceholder via type assertion ([8d15487](https://github.com/knowledgepixels/nanodash/commit/8d15487a1435a5ec3497dcf735d194548453274a))
* redirect resource-part URIs from SpacePage to ResourcePartPage ([a4d241a](https://github.com/knowledgepixels/nanodash/commit/a4d241a69a8120be3ba42dfa0428b225d0c9e3c4))
* resolve LocalUri sentinels during supersede/derive fill ([df8b6a4](https://github.com/knowledgepixels/nanodash/commit/df8b6a41db242acd15a100e14486c7ff5d7cc0b4))
* use absolute nav links in TitleBar ([bdfc693](https://github.com/knowledgepixels/nanodash/commit/bdfc69357fbe61c5be1372166337ebccb3ce34aa)), closes [#450](https://github.com/knowledgepixels/nanodash/issues/450)

### Tests

* cover RootNanopubPlaceholder recognition and resolution ([ac76708](https://github.com/knowledgepixels/nanodash/commit/ac76708965628976083fb4b24ac0d65f9ca93732))

### General maintenance

* Added much more tests for LookupApis ([ab05b60](https://github.com/knowledgepixels/nanodash/commit/ab05b60e35659dbd78b2ddc29327cbde32d2c75f))
* Added tests for LookupApi ([6c53514](https://github.com/knowledgepixels/nanodash/commit/6c53514d3d2b0faca7f4ab3f613650858db4b653))
* bump gson to 2.14.0 ([d36d20f](https://github.com/knowledgepixels/nanodash/commit/d36d20f14a9a7345976ffd58b3b267a894d0d993))
* bump nanopub library to 1.87.0 ([f752baa](https://github.com/knowledgepixels/nanodash/commit/f752baa7aabb62f074194f3b830c466fd00698a4))
* log form-object loss and LRU eviction ([29e1f40](https://github.com/knowledgepixels/nanodash/commit/29e1f4035374c50240158a11e02f67e29813ed41)), closes [#373](https://github.com/knowledgepixels/nanodash/issues/373)
* Mocked away all http calls in LookupApisTest ([1ea3f65](https://github.com/knowledgepixels/nanodash/commit/1ea3f65b3ff5ac4336a8744b36c1bb2abcb692d6))
* remove code duplication ([4f10c5f](https://github.com/knowledgepixels/nanodash/commit/4f10c5f7634630ade46b938d512726e194de2fce))
* setting next snapshot version [skip ci] ([a7687be](https://github.com/knowledgepixels/nanodash/commit/a7687be2b02c33a757124e5431f2bd08a4453375))

### Refactoring

* drop formobj, use PageReference for preview Back ([063c82c](https://github.com/knowledgepixels/nanodash/commit/063c82c20e8cf73ad2a5d2fd0e365fdf1364261c))
* drop the Pinned section from spaces ([2484c71](https://github.com/knowledgepixels/nanodash/commit/2484c714f22fded64028c3ebb425629118c07f79))

## [4.26.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.25.0...nanodash-4.26.0) (2026-04-16)

### Features

* add "show view display query" entry to entity dropdown menus ([1b083e9](https://github.com/knowledgepixels/nanodash/commit/1b083e9614166672f5b2a7a2f37a0a653899310a))
* also strip near-matching parent prefixes from breadcrumb labels ([59608a4](https://github.com/knowledgepixels/nanodash/commit/59608a4207a6dd3e7056d4ac5a95c66a114b4f29))
* simplify breadcrumb labels by stripping parent prefix and colon suffix ([5acef29](https://github.com/knowledgepixels/nanodash/commit/5acef2945ba507b970cd5bfb0c3728dd3a3927be))

### Dependency updates

* **deps:** bump guava 33.5.0-jre -> 33.6.0-jre ([9647ab2](https://github.com/knowledgepixels/nanodash/commit/9647ab22d85d9e0bb374aa4216691bfdb828a971))
* **deps:** bump jackson-dataformat-yaml 3.1.0 -> 3.1.2 ([b2cc696](https://github.com/knowledgepixels/nanodash/commit/b2cc69617a469304d7c08b7e97d1c50c9c799b9b))
* **deps:** bump lodash from 4.17.23 to 4.18.1 ([790a418](https://github.com/knowledgepixels/nanodash/commit/790a418a23123c125060f91851ced9914a91cbbd))
* **deps:** bump mockito 5.21.0 -> 5.23.0 ([606d7b3](https://github.com/knowledgepixels/nanodash/commit/606d7b34239603f44b0628eea9fc1f719fb6357d))
* **deps:** bump org.json 20250517 -> 20251224 ([bf568de](https://github.com/knowledgepixels/nanodash/commit/bf568dea47d3067bfd40df53be3a637dbd873d67))
* **deps:** bump owasp-java-html-sanitizer 20260102.1 -> 20260313.1 ([fa1a6e2](https://github.com/knowledgepixels/nanodash/commit/fa1a6e21658f29a2255738636943795afdbb3683))
* **deps:** bump picomatch ([5710b1b](https://github.com/knowledgepixels/nanodash/commit/5710b1bec843c8513f5a75941fb70b1c1a0fda8a))
* **deps:** bump undici ([a1a5e49](https://github.com/knowledgepixels/nanodash/commit/a1a5e49d861b5acd2754e2df36054089c01cf039))
* **deps:** bump undici from 5.29.0 to 7.24.2 ([d8cc554](https://github.com/knowledgepixels/nanodash/commit/d8cc554ee5e0e53cdb5d36e97f60b81333f24320))
* **deps:** refresh package-lock.json ([8c7e366](https://github.com/knowledgepixels/nanodash/commit/8c7e366f3313cf70257e832c77e709f55f76bd6a))

### Bug Fixes

* align breadcrumb text with page content ([ab2c511](https://github.com/knowledgepixels/nanodash/commit/ab2c5111182e1e5fd4fd0c478131fc859f0f915a))
* cap page store size to avoid long-overflow in DiskPageStore ([0ac0f6f](https://github.com/knowledgepixels/nanodash/commit/0ac0f6fe2384b3237a5d99d99b84896a5e188e7a))
* guard HomePage against missing configured home resource ([62a797a](https://github.com/knowledgepixels/nanodash/commit/62a797a8e1094ce93848e60ee4d8b6d7069c2990))
* handle empty and URI-as-label cases in multi-valued query columns ([e7bb64e](https://github.com/knowledgepixels/nanodash/commit/e7bb64e700272ee0d1a8c893944fbaf25c87eb93))
* hide prefix label on read-only items when it is a raw URL ([d56fd32](https://github.com/knowledgepixels/nanodash/commit/d56fd3275be8c97e45ac2d8a4bb2249f409f1ec4))

### Documentation

* refresh draft-with-ai design notes ([0cb1b82](https://github.com/knowledgepixels/nanodash/commit/0cb1b825ab7aeeb272b50d534ef81797e76baa2c)), closes [#434](https://github.com/knowledgepixels/nanodash/issues/434)

### General maintenance

* **deps-dev:** bump handlebars from 4.7.8 to 4.7.9 ([1631442](https://github.com/knowledgepixels/nanodash/commit/16314421d0c1dcd2a608b0f53972d1f23fec05ef))
* **deps-dev:** bump lodash-es from 4.17.23 to 4.18.1 ([04c8a73](https://github.com/knowledgepixels/nanodash/commit/04c8a73242c980080881836bb1ece29a469aca57))
* setting next snapshot version [skip ci] ([d24c854](https://github.com/knowledgepixels/nanodash/commit/d24c8545c6876809936f17204fccb3dab52dd0a7))

## [4.25.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.24.0...nanodash-4.25.0) (2026-04-14)

### Features

* add creator and date to suggested-templates-get-started view ([7e38120](https://github.com/knowledgepixels/nanodash/commit/7e38120f9c011f8d195831cb22f4bc38d62cc39f))
* add filter field to list/nanopubset/paragraph views, convert publish page panels to proper views ([9153923](https://github.com/knowledgepixels/nanodash/commit/91539235a73729e8b8a4d641b8d222f2a6448185))
* convert home page fixed lists to proper views with dropdown menus ([#435](https://github.com/knowledgepixels/nanodash/issues/435)) ([c87bff3](https://github.com/knowledgepixels/nanodash/commit/c87bff3ec078103d88bf10853e85fe555f605b90))
* convert topcreators and latestusers on /userlist to proper views ([c7b22ab](https://github.com/knowledgepixels/nanodash/commit/c7b22ab0dde1b23bd5011496f69c48a17607bf78))
* drive home page views from configurable maintained resource ([419aacd](https://github.com/knowledgepixels/nanodash/commit/419aacdbdcf55bac0cdee194572a7a85136f74c6))
* enable sortable column headers in tabular views ([4ab16c4](https://github.com/knowledgepixels/nanodash/commit/4ab16c49b28e9ddd8dbecb9fa3d58110b74f0fd2))
* implement ItemListView, fix async col class and page size propagation ([2505d21](https://github.com/knowledgepixels/nanodash/commit/2505d21456e546dc9f8360ee79e3bab670637d38))
* link template_iri columns to /publish page in tabular views ([0ef2179](https://github.com/knowledgepixels/nanodash/commit/0ef2179995ee74e7e418df02ed7ee44841c329b0))
* revert creator/date from get-started view, add rocket icon to title ([3ecf58e](https://github.com/knowledgepixels/nanodash/commit/3ecf58e2166c8cd478851d54418ce94db4560b77))
* truncate link labels longer than 120 chars to 100 chars in table cells ([252a21b](https://github.com/knowledgepixels/nanodash/commit/252a21b28073dcbe99c252dada0d12fdc10397d5))
* update default user profile view to latest-nanopubs-by-user ([269a789](https://github.com/knowledgepixels/nanodash/commit/269a789077a12f65c6ae22186c497661f526d939))

### Bug Fixes

* apply user's default license per-request instead of caching it globally ([c5ae22a](https://github.com/knowledgepixels/nanodash/commit/c5ae22a7ed1ff1249e69460b74f9749bb53ee9b0)), closes [#429](https://github.com/knowledgepixels/nanodash/issues/429)
* downgrade ClientAbortException to debug log in RDF downloads ([2919a53](https://github.com/knowledgepixels/nanodash/commit/2919a538adc918c4c03a69d4c7957b7496806c78))
* guard against null viewIri in ViewDisplayMenu showAddToOwn condition ([55c9b12](https://github.com/knowledgepixels/nanodash/commit/55c9b12ecdb5569180ce881ccf64683ef6e49c0c))
* move home-footer inside ViewList so it participates in alternating row-section backgrounds ([dea9665](https://github.com/knowledgepixels/nanodash/commit/dea9665518e5a5a2058f856023619fc1e2af99cb))
* pass configured registry URL to PublishNanopub to avoid null server URL ([23060f3](https://github.com/knowledgepixels/nanodash/commit/23060f3d579316084ae166ab1b9f10d4fd11aa79))
* remove col wrapper nesting for topcreators and latestusers on /userlist ([476babf](https://github.com/knowledgepixels/nanodash/commit/476babfaed2bc6d11b1db495d760f15b3cf5d3a5))
* remove col wrapper nesting in TemplateList and use item-list for popular templates ([638fe35](https://github.com/knowledgepixels/nanodash/commit/638fe35ec8db308c774f275ba8706d3f7d6a2422))
* render template_iri cell as proper <a> link ([6eb3352](https://github.com/knowledgepixels/nanodash/commit/6eb3352ee00617dddc39de030479e209d686bc18))
* render template_iri links as raw HTML <a> labels ([3e337d4](https://github.com/knowledgepixels/nanodash/commit/3e337d4d338ef86679f64ae53937c9ffe993316e))
* render user_iri links as raw HTML <a> always pointing to UserPage ([4fc0937](https://github.com/knowledgepixels/nanodash/commit/4fc0937c532602f4628638de098ec35d17799916))
* route template_iri links to publish page instead of explore page ([ef6d757](https://github.com/knowledgepixels/nanodash/commit/ef6d757f03f4d5d4f9bffdd80304c4750a10a614))
* sort tabular view columns by display label when available ([d337a9d](https://github.com/knowledgepixels/nanodash/commit/d337a9d6788e5d077ef4ce5b13add058d392b9dd))
* truncate long labels in nanopub set view header links ([61b58ae](https://github.com/knowledgepixels/nanodash/commit/61b58ae108b50e85ba1fb63da9a74e7697d46845))
* update latestusers view URI to corrected nanopub with template refs ([911cf22](https://github.com/knowledgepixels/nanodash/commit/911cf22bf2cf8708f2c17424c961feb32b61895e))
* use ExternalLink for template_iri links so body text renders correctly ([571c469](https://github.com/knowledgepixels/nanodash/commit/571c46933fcb144798f809ab34b90c0041968803))
* use getShortDisplayName for unapproved/unknown pubkey agent links ([376f3d8](https://github.com/knowledgepixels/nanodash/commit/376f3d8254d20004b22e8792fb4a891f55798fb3))

### General maintenance

* setting next snapshot version [skip ci] ([5169732](https://github.com/knowledgepixels/nanodash/commit/5169732b3ddfd058b5356e18e2ed79c876bceb18))

### Style improvements

* fix icon indent for .users context, reduce global indent to -1em ([df9ab03](https://github.com/knowledgepixels/nanodash/commit/df9ab034ca325e2e48de60491ad472322d6cebc0))
* hide bullet for list items with inline user or form icons ([174a310](https://github.com/knowledgepixels/nanodash/commit/174a3100a6f36e2275d4a012e7f715d60424db46))
* negative indent so user/form icons occupy the bullet space ([92196b6](https://github.com/knowledgepixels/nanodash/commit/92196b6203a079fd52f3724b2b65027adec47e01))

## [4.24.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.23.1...nanodash-4.24.0) (2026-04-08)

### Features

* redirect to profile page after login if no intro published, add "add to my own profile" to view display menus ([92e5bd1](https://github.com/knowledgepixels/nanodash/commit/92e5bd111fdf119dbe7abf373fdeeae04b199ad5))

### Bug Fixes

* remove AjaxSelfUpdatingTimerBehavior causing repeated GET requests on search page ([6853efd](https://github.com/knowledgepixels/nanodash/commit/6853efdf85629621582a20141fc6082fe89813f5)), closes [#432](https://github.com/knowledgepixels/nanodash/issues/432)

### General maintenance

* setting next snapshot version [skip ci] ([4cecf6d](https://github.com/knowledgepixels/nanodash/commit/4cecf6d5359afc6e3fec4cdf81997dd3507023b1))

## [4.23.1](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.23.0...nanodash-4.23.1) (2026-04-07)

### Bug Fixes

* add charset=utf-8 to RDF download content type ([f5cb026](https://github.com/knowledgepixels/nanodash/commit/f5cb026e95afdaa414020d4bcdbc000d532f9e38))
* prevent browser caching of RDF download responses ([f4789b8](https://github.com/knowledgepixels/nanodash/commit/f4789b889b95ae7d368b21b5b5b739f690590247))
* update get-newer-versions-of-np query to latest version ([ef5ffed](https://github.com/knowledgepixels/nanodash/commit/ef5ffed76572ee0faaf2eb577c9405c82d79b36b))

### General maintenance

* setting next snapshot version [skip ci] ([b8bf1de](https://github.com/knowledgepixels/nanodash/commit/b8bf1ded152959ec6603029d1bcc1cd92c4c9435))

## [4.23.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.22.0...nanodash-4.23.0) (2026-04-01)

### Features

* add assertion-only download links to explore page ([d0ed547](https://github.com/knowledgepixels/nanodash/commit/d0ed5478713981e3324b726676959ee9396a852b))
* add assertions-only download and RDF/XML format ([5a20e69](https://github.com/knowledgepixels/nanodash/commit/5a20e69ba4fada0ad5805617378b1160f5257ed9))
* add Download RDF feature for pages ([#422](https://github.com/knowledgepixels/nanodash/issues/422)) ([815521f](https://github.com/knowledgepixels/nanodash/commit/815521f318d414a20686bf528b988eadc011d08e))
* add namespace prefixes to assertion-only output ([73a1b98](https://github.com/knowledgepixels/nanodash/commit/73a1b986b12c55299c1ea06fe47f6ccc74456f94))
* add raw page content download to list page ([5ec8013](https://github.com/knowledgepixels/nanodash/commit/5ec801365ec64358dba405e49f642827a1198b94))
* include np_multi_iri results in RDF download ([9ce707a](https://github.com/knowledgepixels/nanodash/commit/9ce707af3d68a2c31a342ea5f71fbc2aee6c5653))
* include page-specific nanopubs and fix sync loading in RDF download ([be85e35](https://github.com/knowledgepixels/nanodash/commit/be85e35ea298e2da66382dab2c063e394e62b22b))
* include part definition nanopub in RDF download ([cd53872](https://github.com/knowledgepixels/nanodash/commit/cd5387297b74182b0348930b6453022a4e462702))
* match ExplorePage "Raw formats" style for RDF download links ([c4e0549](https://github.com/knowledgepixels/nanodash/commit/c4e054918eab858ae9c865daa807cae467e281b8))
* rename RDF download label to "Raw page content" ([ca61938](https://github.com/knowledgepixels/nanodash/commit/ca619384f07dea12ee0f49e44f72fb58b22af047))

### Bug Fixes

* cache nanopub locally after publishing to avoid registry race condition ([50a5526](https://github.com/knowledgepixels/nanodash/commit/50a5526136f8867f7588a633dfeb6e2233a2a1ad)), closes [#423](https://github.com/knowledgepixels/nanodash/issues/423)
* disable Publish button after click to prevent double submissions ([89229bf](https://github.com/knowledgepixels/nanodash/commit/89229bfd65e928d0af0d2f5b5270185f61780ec5)), closes [#419](https://github.com/knowledgepixels/nanodash/issues/419)
* ensure space admin data is loaded before filtering view displays ([ed84846](https://github.com/knowledgepixels/nanodash/commit/ed8484680959a278b3f598a4245584ed3c5cefbb)), closes [#418](https://github.com/knowledgepixels/nanodash/issues/418)
* fall back to ExplorePage when confirm page instantiation fails ([ff2368e](https://github.com/knowledgepixels/nanodash/commit/ff2368e073295862c922c23d2404e42ec7f92d5c)), closes [#423](https://github.com/knowledgepixels/nanodash/issues/423)
* fall back to raw value when _label query result is empty ([933c44b](https://github.com/knowledgepixels/nanodash/commit/933c44be8aaaa4f0a9d5033a131dec4b03eb335d))
* harmonize PreviewPage post-publish refresh delay to 5s ([f3213b6](https://github.com/knowledgepixels/nanodash/commit/f3213b669a7be03d1ed6b44afa9f4610c34c05b0)), closes [#423](https://github.com/knowledgepixels/nanodash/issues/423)
* skip notifyNanopubPublished when publishing failed ([59a93e2](https://github.com/knowledgepixels/nanodash/commit/59a93e2add4534e6048bce8664091cd87f05744e)), closes [#423](https://github.com/knowledgepixels/nanodash/issues/423)
* skip null queries to prevent NPE on Query page ([6bb5029](https://github.com/knowledgepixels/nanodash/commit/6bb502904c03137014f20fa3e6fdccbbbb072750)), closes [#426](https://github.com/knowledgepixels/nanodash/issues/426)
* use Ajax for Yasgui redirect to avoid 502 from large Location header ([09bb687](https://github.com/knowledgepixels/nanodash/commit/09bb687ed41fd3775dc4c84b8703a67b94459633))
* wrap multiple nanopubs in JSON array for JSON-LD format ([e71623c](https://github.com/knowledgepixels/nanodash/commit/e71623c69833de2bf6af5f34fd1e81060df58200))

### Tests

* add unit tests for DownloadRdfPage ([36c0a8f](https://github.com/knowledgepixels/nanodash/commit/36c0a8fc46f00cc89b1bbdb60950d91b4ac38c54))

### General maintenance

* setting next snapshot version [skip ci] ([b8a69af](https://github.com/knowledgepixels/nanodash/commit/b8a69affe8e37822e9449f9ea61f5bf31e12a50e))
* update push-nanopub-test.sh script ([cde5840](https://github.com/knowledgepixels/nanodash/commit/cde58401eeeef780f8bdbc71dc8ff4a66950f5f6))

### Refactoring

* split _multi_iri URIs on any whitespace sequence ([226e450](https://github.com/knowledgepixels/nanodash/commit/226e450a4d63f3ec5298b7ab155eeca160c9ae40))

## [4.22.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.21.0...nanodash-4.22.0) (2026-03-30)

### Features

* add _multi_val SPARQL result pattern for mixed literal/IRI values ([808b39a](https://github.com/knowledgepixels/nanodash/commit/808b39ab99d4c80b0e2fdff119ab56259999376c))
* add "refresh now" to view display dropdown menu for logged-in users ([3554c58](https://github.com/knowledgepixels/nanodash/commit/3554c58073dae894fc59037c4279cd6fe2193a50))
* recognize HTML in _multi and _multi_val literal table cells ([ee02e5d](https://github.com/knowledgepixels/nanodash/commit/ee02e5dac8a306a3135228c66b38ab9e9c109c25))
* support <pre> in HTML sanitization and improve _multi_val handling ([946648c](https://github.com/knowledgepixels/nanodash/commit/946648ce9be4d4e31b7bc2680c97fe41ec356369))

### Bug Fixes

* let view display declarations override titles and structural position ([92d7fcd](https://github.com/knowledgepixels/nanodash/commit/92d7fcd13a7d48fab3e8bbd0291170ac1c82a6f8))
* preserve "nanodash.net" in pubkey location name instead of stripping to "net" ([5f9d078](https://github.com/knowledgepixels/nanodash/commit/5f9d078ffbb3ef4717fb0252f9e6b71167b45d5e))
* prevent Edge autofill from breaking Kendo date pickers ([d60b2aa](https://github.com/knowledgepixels/nanodash/commit/d60b2aa03afabda0fcab22ccaedea3bb8da4f73c))
* prevent query hangs from thread pool exhaustion and unbounded busy-wait loops ([9496483](https://github.com/knowledgepixels/nanodash/commit/94964839e0bc48f755c01f8934f3a7f5f65e493a))
* read 'label' URL parameter on ResourcePartPage ([6587a9d](https://github.com/knowledgepixels/nanodash/commit/6587a9d96e2c18b5a1bce2dc7482c6ed0e45f113))
* sort named users before ID-only users in space user lists ([c8f0b63](https://github.com/knowledgepixels/nanodash/commit/c8f0b634de25d0319e0559e179bba9da90d19d6e))
* switch to nanopub-java snapshot with connection pool fix ([5d6cd34](https://github.com/knowledgepixels/nanodash/commit/5d6cd349aa4e0957b30455e54dadbcccdc6b61c0))

### Documentation

* add plan for custom domain support ([73fe216](https://github.com/knowledgepixels/nanodash/commit/73fe216b934d6ec8c863a9bc0607232f618f0012))

### General maintenance

* setting next snapshot version [skip ci] ([0039623](https://github.com/knowledgepixels/nanodash/commit/0039623afac5cedf812a3e4a5f48e8457f2b02c6))
* update nanopub dependency to 1.86.2 ([a2c2a3e](https://github.com/knowledgepixels/nanodash/commit/a2c2a3e2b2f75b124af715ad73f203fac6ea36cf))

### Refactoring

* remove unused looksLikeSpaceSeparatedIris method ([d25e3d4](https://github.com/knowledgepixels/nanodash/commit/d25e3d4443f45fb5797907c19bb8d5896f315ba4))

## [4.21.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.20.0...nanodash-4.21.0) (2026-03-23)

### Features

* add emojis to space type section titles ([fceaf9f](https://github.com/knowledgepixels/nanodash/commit/fceaf9fc0d46936fce356763ef96271b7744576f))
* add upcoming events table view to home page and make nanopub set items-per-page configurable ([2065cb1](https://github.com/knowledgepixels/nanodash/commit/2065cb12328fbbe002e37c35c3c6fce7a731e7f1))
* move space admin actions into URI dropdown menu and hide empty maintained resources ([459321f](https://github.com/knowledgepixels/nanodash/commit/459321fbc056b09626d1a8b685f456219166b107))
* refresh cache and redirect to new space/resource after publish ([bc3c3b1](https://github.com/knowledgepixels/nanodash/commit/bc3c3b1e13e99e93fc44dd1fbc18aaef01ef142a))
* support multi-value columns in SPARQL query results ([#412](https://github.com/knowledgepixels/nanodash/issues/412)) ([a653d74](https://github.com/knowledgepixels/nanodash/commit/a653d74a25027f8f2f2a8c32ab78015be6352e66))

### Bug Fixes

* accept admin pubkeys regardless of approval status ([19ab7cf](https://github.com/knowledgepixels/nanodash/commit/19ab7cfe18ed9c1ff135dff7f6e218dc5442d20d))
* adjust paragraph-header spacing ([4247c12](https://github.com/knowledgepixels/nanodash/commit/4247c12592ae5956667a94f39fce6ae340b41f4c))
* allow appliesTo and appliesToInstancesOf to work together in view displays ([3c05707](https://github.com/knowledgepixels/nanodash/commit/3c057071abfd02b168bfe29ad552744de9da3361))
* avoid premature redirect and spinners during background refresh ([4fc02be](https://github.com/knowledgepixels/nanodash/commit/4fc02be90b715ff228f4504d54298ca1887cc9df))
* clean up ProfilePage with consistent styling and better layout ([147231b](https://github.com/knowledgepixels/nanodash/commit/147231b0194ef3c339e30fa35efaad9eacea3c2c))
* improve resilience to API outages and reduce log noise ([46029cb](https://github.com/knowledgepixels/nanodash/commit/46029cba8ab9668c98a3bda67096a8797d1f0efc))
* increase max URI/header size to 64 KB for large nanopub TriG URLs ([0ba746b](https://github.com/knowledgepixels/nanodash/commit/0ba746b4b9ad26dece55c9d988e3dc36747734b4))
* increase post-publish refresh delay from 3s to 5s ([1a06b21](https://github.com/knowledgepixels/nanodash/commit/1a06b21d8e0d916aa678661259cea616ee3fdfe6))
* periodically refresh repository data and propagate publish events ([a84d7b4](https://github.com/knowledgepixels/nanodash/commit/a84d7b4d52809c233f034ddb111ac9d99b9c54a6))
* remove unnecessary lazy-loading spinners from space lists ([fd0aa46](https://github.com/knowledgepixels/nanodash/commit/fd0aa462d1afc5834f2f81b4d456085ec5528352))
* resolve view displays to latest version and fix stale data on refresh ([b4a2c27](https://github.com/knowledgepixels/nanodash/commit/b4a2c277c1e390b6936fb799dd989ec3406bc882))
* show space and maintained resource labels instead of URI suffixes when linked ([e505a84](https://github.com/knowledgepixels/nanodash/commit/e505a8463132af38362f7bd50794bbca0582933f))
* update emojis for Event space type and instances list ([ae9fc20](https://github.com/knowledgepixels/nanodash/commit/ae9fc209bbaae9de9778aee46084cd947c7e2e78))
* update Space and MaintainedResource data when root nanopub changes ([2e8bc31](https://github.com/knowledgepixels/nanodash/commit/2e8bc313130faef44f0414ebbf8c92698d3d7679)), closes [#408](https://github.com/knowledgepixels/nanodash/issues/408)
* update space type emojis for project, initiative, and consortium ([ba100e2](https://github.com/knowledgepixels/nanodash/commit/ba100e24d197aa3b7fea7611c251f219e2fb0f50))
* use ExternalLinkWithActionsPanel for alternative ID links ([95b44ce](https://github.com/knowledgepixels/nanodash/commit/95b44cecc4eea9719e4a457ad4ebdfb4ce203248)), closes [#407](https://github.com/knowledgepixels/nanodash/issues/407)

### General maintenance

* setting next snapshot version [skip ci] ([e465191](https://github.com/knowledgepixels/nanodash/commit/e4651910647f5534d7f45adcfe6ef7502fc456f8))

## [4.20.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.19.0...nanodash-4.20.0) (2026-03-18)

### Features

* add emoji icons to section headers across the app ([8d528fd](https://github.com/knowledgepixels/nanodash/commit/8d528fd970e642f13bba3b123789d7de88f444e9))
* add Noto Emoji monochrome font for consistent emoji rendering ([6b9190f](https://github.com/knowledgepixels/nanodash/commit/6b9190f0f12f8acbf0c986f470a5c82eb6492ea2))
* auto-wrap leading emoji in headings via JS ([118e77d](https://github.com/knowledgepixels/nanodash/commit/118e77d94919225f2d1786f1c135887382076dbb))
* style emoji spans with blue gradient and larger size ([2c3a3e2](https://github.com/knowledgepixels/nanodash/commit/2c3a3e2710c95df63cce3e4a2c0c115c5be988dd))
* support nanopub preview via base64url-encoded TriG in URL ([#403](https://github.com/knowledgepixels/nanodash/issues/403)) ([42f1dab](https://github.com/knowledgepixels/nanodash/commit/42f1dabc59694c58e18ca02b3b9f392b1e1c5d97))
* use flat theme blue for emoji instead of gradient ([8c2ed26](https://github.com/knowledgepixels/nanodash/commit/8c2ed26e4ba85118d34265e1de05b268a8561a64)), closes [#0B73DA](https://github.com/knowledgepixels/nanodash/issues/0B73DA)

### Bug Fixes

* move references/status to own row, fix stray paneltitlerow bars ([6a84408](https://github.com/knowledgepixels/nanodash/commit/6a844084dcb0b5365fec1964452836e2305ddd7b))
* rename "Resources" to "Maintained Resources" on space page ([399d749](https://github.com/knowledgepixels/nanodash/commit/399d749bf584d6615921064a424178c1dba64638))
* simplify info panel layout, add URI to references page, tweak icons ([50e7060](https://github.com/knowledgepixels/nanodash/commit/50e7060f427f1898ddac3e09279d68fe26fc838b))
* use WicketApplication in ViewPageTest for NanodashSession support ([5f918f0](https://github.com/knowledgepixels/nanodash/commit/5f918f07c60c44eb4d32ae60b7de28b4a9036a2c))

### General maintenance

* setting next snapshot version [skip ci] ([301768e](https://github.com/knowledgepixels/nanodash/commit/301768e5f74b504c52eb23472bc4b4eacc2a6202))

### Refactoring

* redesign Explore page layout and extract References page ([eeb1e15](https://github.com/knowledgepixels/nanodash/commit/eeb1e159d8bcb3b33e065a2dd5e700ca63efdadd))

## [4.19.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.18.0...nanodash-4.19.0) (2026-03-16)

### Features

* auto-merge release branch back into master after publishing ([39c6ac1](https://github.com/knowledgepixels/nanodash/commit/39c6ac11c9d8326233fa1a6ada9f63ac77897c3a))

### Bug Fixes

* add robots.txt to reduce bot-driven cache pollution ([#401](https://github.com/knowledgepixels/nanodash/issues/401)) ([2fe9541](https://github.com/knowledgepixels/nanodash/commit/2fe9541115dd7489162395f7a6cab74d1e3bc9d9))
* add viewport meta tag to QueryPage for correct mobile rendering ([732b1b9](https://github.com/knowledgepixels/nanodash/commit/732b1b9d775f7fdb977f47922afe53d53128a708))
* bound ApiCache with Guava Cache to prevent unbounded memory growth ([#401](https://github.com/knowledgepixels/nanodash/issues/401)) ([56c6fa0](https://github.com/knowledgepixels/nanodash/commit/56c6fa0ed4318f9e291ddd4af3a67af4ee96950a))
* bound remaining static caches with Guava Cache ([#401](https://github.com/knowledgepixels/nanodash/issues/401)) ([b58e926](https://github.com/knowledgepixels/nanodash/commit/b58e926b5b840d18b30092cf9d96ff78d34d2894))
* clean up session forms after publish and cap at 20 ([#401](https://github.com/knowledgepixels/nanodash/issues/401)) ([a8f86ed](https://github.com/knowledgepixels/nanodash/commit/a8f86ed7d0935515fe0bd71d13b46876b6dcda32))
* close leaked streams and HTTP entities ([#401](https://github.com/knowledgepixels/nanodash/issues/401)) ([94d9669](https://github.com/knowledgepixels/nanodash/commit/94d966973d5737aa7f08fce9c857e1ae09db5f02))
* constrain form fields to viewport width on narrow screens ([041503b](https://github.com/knowledgepixels/nanodash/commit/041503b4a2763b7fa6a708ae860ecb6dbe5489d2))
* force API cache refresh in Space data update ([#401](https://github.com/knowledgepixels/nanodash/issues/401)) ([b981083](https://github.com/knowledgepixels/nanodash/commit/b9810835b5100313178f3f9275e5bb9507d9035b))
* make images horizontally scrollable on narrow screens ([7b51058](https://github.com/knowledgepixels/nanodash/commit/7b510582a67469c70e1eb44661b45306e25a6fb3))
* reduce excess whitespace on query page in narrow screen mode ([33e4060](https://github.com/knowledgepixels/nanodash/commit/33e40605114ac0fe6bcb74924a5237d5d2a03e39))
* reduce forcedGet timeout and use exponential backoff ([#401](https://github.com/knowledgepixels/nanodash/issues/401)) ([d486a61](https://github.com/knowledgepixels/nanodash/commit/d486a61f23ad01fbcc866802eb4607fa900ea38e))
* replace unbounded thread creation with shared thread pool ([#401](https://github.com/knowledgepixels/nanodash/issues/401)) ([a068d1b](https://github.com/knowledgepixels/nanodash/commit/a068d1bbeb16b79f7fb83eb38ad8b2a3c8c771e3))
* responsive form fields and fullstop in nanopub statements ([4f8268c](https://github.com/knowledgepixels/nanodash/commit/4f8268cb0e7828920f929bdc7f151688787cdb65))
* update tests for Guava Cache and handle null query ID ([#401](https://github.com/knowledgepixels/nanodash/issues/401)) ([b1ffd3d](https://github.com/knowledgepixels/nanodash/commit/b1ffd3d2fa94cab6d11f9f43e9717e43d302fa79))
* use ONE_PASS_RENDER so browser refresh creates fresh pages ([#401](https://github.com/knowledgepixels/nanodash/issues/401)) ([e03c615](https://github.com/knowledgepixels/nanodash/commit/e03c61594ad17ffe4d6c1361cc9ab757f6c45afb))
* wrap session formMap with synchronizedMap for thread safety ([#401](https://github.com/knowledgepixels/nanodash/issues/401)) ([9f928f8](https://github.com/knowledgepixels/nanodash/commit/9f928f838d6969a7bc6aa9cb256e96c8f184822f))

### General maintenance

* setting next snapshot version [skip ci] ([71e6e5b](https://github.com/knowledgepixels/nanodash/commit/71e6e5b9378508b891ce125a5aa23dbfa8211d0b))

## [4.18.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.17.0...nanodash-4.18.0) (2026-03-14)

### Features

* add mobile navigation toggle using logo icon ([#83](https://github.com/knowledgepixels/nanodash/issues/83)) ([2f0aa1b](https://github.com/knowledgepixels/nanodash/commit/2f0aa1bf324f4e3783caba1b26c1100a19a57086))
* add responsive CSS rules behind max-width 768px breakpoint ([#83](https://github.com/knowledgepixels/nanodash/issues/83)) ([15453a6](https://github.com/knowledgepixels/nanodash/commit/15453a637477f12ae9769464de0c96b61e8845e6))
* enable responsive layout — add viewport meta tag, remove min-width ([#83](https://github.com/knowledgepixels/nanodash/issues/83)) ([98f9b4c](https://github.com/knowledgepixels/nanodash/commit/98f9b4ceecf0a1728940017cdd56f146f0fc44b5))
* make Pinned section read-only and hide when empty ([#393](https://github.com/knowledgepixels/nanodash/issues/393)) ([8df01f0](https://github.com/knowledgepixels/nanodash/commit/8df01f0704c1a6d4ebf26284b2f6036458790f52))
* navigate directly to user/space/resource pages for their URIs ([#396](https://github.com/knowledgepixels/nanodash/issues/396)) ([ea9cf9d](https://github.com/knowledgepixels/nanodash/commit/ea9cf9dc2edb3f7745cc1534c2c8e344941e4edf))
* show start and end time for single-day Spaces ([#390](https://github.com/knowledgepixels/nanodash/issues/390)) ([5b75041](https://github.com/knowledgepixels/nanodash/commit/5b7504117f6677942ee610246b5c94b18b9ed817))

### Bug Fixes

* align paneltitlerow buttons with flex layout ([cc422f5](https://github.com/knowledgepixels/nanodash/commit/cc422f5254ad31bb2dab13391f848ac73c58fd65))
* ensure periodic refresh triggers recalculation of Space roles and members ([#391](https://github.com/knowledgepixels/nanodash/issues/391)) ([584ede6](https://github.com/knowledgepixels/nanodash/commit/584ede6a619acfba6afb8b5ff1a036179099e0b0))
* remove noisy unconditional log in Space.triggerDataUpdate() ([e53308c](https://github.com/knowledgepixels/nanodash/commit/e53308c26e646d49058f97e9e5ac98017d8f9d1a))
* responsive polish — dropdowns, tooltips, tables, form elements ([#83](https://github.com/knowledgepixels/nanodash/issues/83)) ([4d8635b](https://github.com/knowledgepixels/nanodash/commit/4d8635b7eb04c37c036720ccaada351ee9627e67))
* responsive table vertical scroll and panel title dropdown alignment ([0bc284a](https://github.com/knowledgepixels/nanodash/commit/0bc284a52b61bdf35a263f6fbeb17b9a621e958c))
* show view action buttons to all users, restrict to owner on user pages ([3b2c8e5](https://github.com/knowledgepixels/nanodash/commit/3b2c8e57cc7fffa16adbd13875196dba5a6e5888))

### Documentation

* Added important note for docker-compose.yml ([6c58f7f](https://github.com/knowledgepixels/nanodash/commit/6c58f7f7cf5bf2bd6c9232aee8ed367c35ab2e2c))

### General maintenance

* setting next snapshot version [skip ci] ([685794c](https://github.com/knowledgepixels/nanodash/commit/685794c3736145f081f3b97616fd9d42e9fbc22c))

## [4.17.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.16.0...nanodash-4.17.0) (2026-03-13)

### Features

* replace title bar nav with logo dropdown menu ([#293](https://github.com/knowledgepixels/nanodash/issues/293)) ([caafcef](https://github.com/knowledgepixels/nanodash/commit/caafcefe6c9ce809375e62bf789d07946cc4b83f))
* show user profile image icon in title bar ([#293](https://github.com/knowledgepixels/nanodash/issues/293)) ([323377b](https://github.com/knowledgepixels/nanodash/commit/323377bdc8db3ca8bd9410f09f59b3b331a3555b))
* use icon logo in title bar and full logo on home page ([#293](https://github.com/knowledgepixels/nanodash/issues/293)) ([fd779e1](https://github.com/knowledgepixels/nanodash/commit/fd779e14f7f9435e061d9aa29386673d95dde0ba))
* **UserPage:** add dropdown menu with Explore and Show Full Channel ([#387](https://github.com/knowledgepixels/nanodash/issues/387)) ([ebef061](https://github.com/knowledgepixels/nanodash/commit/ebef0612f0b7bf1ebca88ba956306f5667282b1f))
* **UserPage:** move "+ view display" button to top section ([#387](https://github.com/knowledgepixels/nanodash/issues/387)) ([cb51957](https://github.com/knowledgepixels/nanodash/commit/cb51957933e4682a8481baa6fd77e8b5534d8f88))
* **ViewDisplayMenu:** add deactivate option and post-publish redirect ([#387](https://github.com/knowledgepixels/nanodash/issues/387)) ([716b23d](https://github.com/knowledgepixels/nanodash/commit/716b23d6b1e7d60dd623b8e680af510ac776386d))

### Dependency updates

* **core-deps:** update tools.jackson.dataformat:jackson-dataformat-yaml dependency to v3.1.0 ([4f0382e](https://github.com/knowledgepixels/nanodash/commit/4f0382ea3ae7537d93344aebaf26f132aae9f221))
* **deps:** bump release dependencies ([522ce36](https://github.com/knowledgepixels/nanodash/commit/522ce36ffa5d6517977d3ce707dba82f2cf4843e))

### Bug Fixes

* **ApiCache:** honor forced flag and refresh view list on deactivate ([#387](https://github.com/knowledgepixels/nanodash/issues/387)) ([bebea58](https://github.com/knowledgepixels/nanodash/commit/bebea58212ddee916468e069237957a866eab09e))
* **ProfileLicenseItem:** update default license template ([e1f5d50](https://github.com/knowledgepixels/nanodash/commit/e1f5d50f62817cbaf91b8af790945fba85b03e0e))
* restrict view action buttons to admins and own profile ([#387](https://github.com/knowledgepixels/nanodash/issues/387)) ([9707c37](https://github.com/knowledgepixels/nanodash/commit/9707c371488ea78cd315ae1febf65faeb88a96e8))
* **style:** fix URI and Explore button layout on user page ([#385](https://github.com/knowledgepixels/nanodash/issues/385)) ([0940234](https://github.com/knowledgepixels/nanodash/commit/09402345829f09780a15266f4019e7afd745097e))
* **style:** prevent extra whitespace on non-square profile images ([64c4b65](https://github.com/knowledgepixels/nanodash/commit/64c4b65524153d6fc9ee3ea6e70721a768e97db9))
* **ViewDisplay:** fix deactivation filtering for all views ([#387](https://github.com/knowledgepixels/nanodash/issues/387)) ([2596828](https://github.com/knowledgepixels/nanodash/commit/259682845b2ebc5cd4d773cb0349597c6d9cb857))

### General maintenance

* **chore-deps:** update org.wicketstuff:* dependency to v10.8.0 ([5897703](https://github.com/knowledgepixels/nanodash/commit/5897703887ca29ec091f35fd8923091890282088))
* setting next snapshot version [skip ci] ([ad1adb7](https://github.com/knowledgepixels/nanodash/commit/ad1adb7ecae2aa8ad3e6947fff48b52bc777293b))

### Style improvements

* append "..." to all publish-page button and menu labels ([#387](https://github.com/knowledgepixels/nanodash/issues/387)) ([28ee2c5](https://github.com/knowledgepixels/nanodash/commit/28ee2c5d280f789b312de9c1ef77fc2d3f05bd23))

### Refactoring

* move "+ view display" button to top section on all pages ([#387](https://github.com/knowledgepixels/nanodash/issues/387)) ([c30fa10](https://github.com/knowledgepixels/nanodash/commit/c30fa10b60bcdb8b82bef30102edccab12791a35))
* **NanodashPreferences:** update to use YAMLMapper and handle JacksonException ([66d885d](https://github.com/knowledgepixels/nanodash/commit/66d885d999faa7a06b158dbd23804d73344f08fd))
* **StatusLine:** standardize status line identifiers and improve HTML structure ([7a3ddda](https://github.com/knowledgepixels/nanodash/commit/7a3ddda1251d0e997b0890f9c058e13b86a66787))

## [4.16.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.15.2...nanodash-4.16.0) (2026-03-11)

### Features

* **AgentChoiceItem:** implement dynamic user icon rendering based on user selection ([c90d867](https://github.com/knowledgepixels/nanodash/commit/c90d8679eb1663835c103a4a74c71ac21256caa7))
* **ItemListElement:** add profile pic rendering when available ([f3b3294](https://github.com/knowledgepixels/nanodash/commit/f3b32944b86a27a21e343698d621219cf6b8a3a3))
* **Profile:** add profile image and license components to user profile page ([9befdaf](https://github.com/knowledgepixels/nanodash/commit/9befdaf3fd3f4130147735843eb12697b9e574ae))
* **QueryApiAccess:** add endpoint constant for retrieving user default license ([2ce6cdb](https://github.com/knowledgepixels/nanodash/commit/2ce6cdbc34a89c4d74951059964bef5318bfb601))
* **QueryPage:** support CONSTRUCT queries ([#380](https://github.com/knowledgepixels/nanodash/issues/380)) ([eade858](https://github.com/knowledgepixels/nanodash/commit/eade858ece492b1d6fb4ccd47585f6367928aced))
* **Template:** add user default license processing ([dec8967](https://github.com/knowledgepixels/nanodash/commit/dec896758aa3db0891686163b262446b7e97dfa1))
* **UserData:** add method to retrieve default license for a user ([2f6a42f](https://github.com/knowledgepixels/nanodash/commit/2f6a42f9ad1135fdd0a4d3d2c70c54bee44a2216))
* **UserPage:** add retrieval and url rendering for user that have a profile picture defined ([6eb1fae](https://github.com/knowledgepixels/nanodash/commit/6eb1fae278bf2254f53b1641379b73daefd9cc64))

### Bug Fixes

* **AgentChoiceItem:** update user icon handling ([33fb6ed](https://github.com/knowledgepixels/nanodash/commit/33fb6edea6dbf2816189f429285a020072b60124))
* Forgotten word in documentation of backup keys. ([a91b2c1](https://github.com/knowledgepixels/nanodash/commit/a91b2c16194d67b85681cd1fd28182ff16f9c00b))
* Issue with passing the encryption password to openssl ([8c12173](https://github.com/knowledgepixels/nanodash/commit/8c12173dce41ca7c0a4da931b59ff45d4b0c0d53))
* **ItemListElement:** userIcon was never added to the page with a null userIri ([986af9a](https://github.com/knowledgepixels/nanodash/commit/986af9afa49721990c973ace331af4d9f5330282))
* **NanodashPage:** remove pagetitle to allow it to be dynamic ([84698cc](https://github.com/knowledgepixels/nanodash/commit/84698cca6f8039e74795667315b46387f4abbb03))
* **PublishForm:** update license template URL and adjust related references ([46b9f47](https://github.com/knowledgepixels/nanodash/commit/46b9f47a3f261627cf9580d218696b3a081b04f5))
* Show view action buttons on list views for resources without a space ([6d60802](https://github.com/knowledgepixels/nanodash/commit/6d608029f9a5fd9b3c1648051a5b6bbe69e0a1b5)), closes [#376](https://github.com/knowledgepixels/nanodash/issues/376)
* **style:** add light gray background color to user-icon element ([2844266](https://github.com/knowledgepixels/nanodash/commit/284426655a0eee7ceb517c1c39bfd6b78397e160))
* **style:** add light gray background color to user-profile-pic element ([d40fde1](https://github.com/knowledgepixels/nanodash/commit/d40fde147c786a70a8f4e9fbf9fb44109dd9ee18))
* **style:** add mask to profile pictures as done on knowledgepixels.com ([fb271a7](https://github.com/knowledgepixels/nanodash/commit/fb271a7b67827c5fa6f899204c3c2693788b183d))
* **style:** show profile pics as rounded images in the user page ([609f87a](https://github.com/knowledgepixels/nanodash/commit/609f87a9252182ad6e8572fcbcd849c603a07db7))

### Documentation

* Added info for building the backup-keys docker image ([2f0a2a6](https://github.com/knowledgepixels/nanodash/commit/2f0a2a6bcdbc6e2209e300e0defbe98cc7990518))
* minor fix in documentation of the backup-keys feature ([45247de](https://github.com/knowledgepixels/nanodash/commit/45247de7b80e54385f8ed1a00016b3046cf1b9b8))

### Build and continuous integration

* **deps:** update actions/checkout action to v6.0.2 ([42d916f](https://github.com/knowledgepixels/nanodash/commit/42d916ffa7e92a538c81380f69376fb6210cb84b))

### General maintenance

* **KPXL_TERMS:** add `HAS_DEFAULT_LICENSE` constant to KPXL_TERMS for default license handling ([0178834](https://github.com/knowledgepixels/nanodash/commit/0178834811b9a581e623532efe898ed11a00ca28))
* **NanodashPage:** add stylesheet link in the page header rendering method with current version for cache busting ([9681021](https://github.com/knowledgepixels/nanodash/commit/96810211fb067a0a68bd7a21f9639ad0d8722468))
* **NanodashPage:** create base HTML NanodashPage ([65b7d1d](https://github.com/knowledgepixels/nanodash/commit/65b7d1d081d1e8012f1826d6f084a38f2f62b62f))
* **pages:** add style.css link for local static preview ([02d79f6](https://github.com/knowledgepixels/nanodash/commit/02d79f6504f2bc580a90c82553b8d2cb27e24274))
* remove `update-css-version.sh` script - not needed anymore ([8059209](https://github.com/knowledgepixels/nanodash/commit/8059209d10f251b1d5820764b2b12332b1f0e899))
* setting next snapshot version [skip ci] ([fc78737](https://github.com/knowledgepixels/nanodash/commit/fc78737c16d6cf86ebc02061e18e5efe79c176a4))
* **UserPage, UserListPage:** update code and style for user icon rendering ([7938c37](https://github.com/knowledgepixels/nanodash/commit/7938c370856d3aaf3bbb51eccea48ddc10e66ee0))

### Refactoring

* consolidate appliesTo method across resource classes for improved consistency ([a8c52ca](https://github.com/knowledgepixels/nanodash/commit/a8c52ca6083dfcb09967a64ce7c215f3ea5815d0))
* **PublishForm, TemplateFormPreview:** replace string constants with public static final fields for template URLs ([1ac7fc5](https://github.com/knowledgepixels/nanodash/commit/1ac7fc55ba9f1fa9a59caa0cd8e8222b5f6b083f))
* **PublishForm:** improve error logging for missing publication info template parameters ([6358df4](https://github.com/knowledgepixels/nanodash/commit/6358df41478029d784a08c5dbdeaef25aab27c02))
* **PublishForm:** standardize variable naming for publication info templates ([8fc430f](https://github.com/knowledgepixels/nanodash/commit/8fc430fc3a971c6036efc07f29ee30aa8ee9fec6))
* rename old references to `profiledResource` with new term `resourceWithProfile` for consistency ([e0cab78](https://github.com/knowledgepixels/nanodash/commit/e0cab788d15bb8ab0b6ebfb78e6be2b231d3dd67))
* simplify context resource checks by utilizing AbstractResourceWithProfile ([6fa5481](https://github.com/knowledgepixels/nanodash/commit/6fa5481c11f80aa05d34058992bb343057067a3d))
* **SpacePage:** update constructor ([0a1e075](https://github.com/knowledgepixels/nanodash/commit/0a1e075b832224082de0d6f2adf393f8931f2d21))
* update HTML pages by using wicket extend ([242d0a4](https://github.com/knowledgepixels/nanodash/commit/242d0a4c778de9369d058ad71c80a512612138c1))
* update links in HTML files to use relative paths ([4babb00](https://github.com/knowledgepixels/nanodash/commit/4babb00c4fcc116c0e9438bfd606ad6d6478bfbd))
* update method name casing for pubkey hash retrieval across multiple files ([fa9c2e7](https://github.com/knowledgepixels/nanodash/commit/fa9c2e7daa378c99b9ca34b6527c91bed2a142a6))
* **UserPage:** update HTML page by using wicket extend ([5fdfd1e](https://github.com/knowledgepixels/nanodash/commit/5fdfd1eeb90868bf62f988651825051f6b95c555))

## [4.15.2](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.15.1...nanodash-4.15.2) (2026-03-05)

### Bug Fixes

* Fix race conditions in repository refresh and Space field visibility ([5ba420c](https://github.com/knowledgepixels/nanodash/commit/5ba420c2a60264da0c3b210d2fb01cddda2f85b5)), closes [#374](https://github.com/knowledgepixels/nanodash/issues/374)

### General maintenance

* setting next snapshot version [skip ci] ([996c6b1](https://github.com/knowledgepixels/nanodash/commit/996c6b18412788348577fbb24fc15e7120775a24))

## [4.15.1](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.15.0...nanodash-4.15.1) (2026-03-05)

### Bug Fixes

* Fix earlier issue (this is to trigger release) ([384ba90](https://github.com/knowledgepixels/nanodash/commit/384ba907a1eee000da71913b2dd8dc6fd1853ea8))
* Previous commit was actually fixing a bug, so tagging it here ([cc0d86f](https://github.com/knowledgepixels/nanodash/commit/cc0d86fe4487395be153a542bc63424f1d3451d6))

### General maintenance

* Make inner record serializable, resolving error messages ([8010e5d](https://github.com/knowledgepixels/nanodash/commit/8010e5d8a8d9290cbe44b557d7036ca2cbecd312))
* setting next snapshot version [skip ci] ([a462c09](https://github.com/knowledgepixels/nanodash/commit/a462c096eb08d4bf42c9d64c661d6369e8b85510))

## [4.15.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.14.0...nanodash-4.15.0) (2026-03-04)

### Features

* add `AddViewDisplayButton` component for linking to PublishPage with pre-filled parameters ([60955a0](https://github.com/knowledgepixels/nanodash/commit/60955a0700d0cd99337953c479b1a42fa4c546e8))
* add Umami analytics support (closes [#367](https://github.com/knowledgepixels/nanodash/issues/367)) ([9cdf05e](https://github.com/knowledgepixels/nanodash/commit/9cdf05e9bf431410b403f4085619c5ce800e961a))
* add Umami env vars to docker-compose.override.yml.template ([5fabe1e](https://github.com/knowledgepixels/nanodash/commit/5fabe1e03bf725735dbd1fac0e02f97287c74f7b))
* **BaseDisplayMenu:** add base menu component to be used as core for other components ([05e4dcf](https://github.com/knowledgepixels/nanodash/commit/05e4dcfed24b096c630b55e227835297f9ba364e))
* **ExternalLinkWithActionsPanel:** add panel for showing external links and allowing users to navigate/copy/explore them ([e836ded](https://github.com/knowledgepixels/nanodash/commit/e836deda0780d05b2220568c8ef36154ce2428c8))
* **ExternalLinkWithActionsPanel:** update component so to choose between shown elements (copy icon, explore button, menu) ([62604b6](https://github.com/knowledgepixels/nanodash/commit/62604b6f918ab77e599a5ba6ecd51366fbea6a6f))
* **ExternalLinkWithActionsPanel:** use now the ExploreDisplayMenu to show the explore button and the source nanopub link ([3cd71a6](https://github.com/knowledgepixels/nanodash/commit/3cd71a603ba214bd1c29aafb0c54853af244747b))
* log Umami analytics config status at startup ([83abcc8](https://github.com/knowledgepixels/nanodash/commit/83abcc8a73c6c25a81ad838d0b002aa321e22c18))
* pre-fill query params in ViewDisplayMenu 'show query' link ([7685790](https://github.com/knowledgepixels/nanodash/commit/768579056b43d0f2f26d10ceb85ed1ebdd7d23d8))
* **QueryPage:** auto-fill Yasgui placeholders with entered parameter values ([#370](https://github.com/knowledgepixels/nanodash/issues/370)) ([dc37f46](https://github.com/knowledgepixels/nanodash/commit/dc37f463a3816af80a5460ee02ec8a33759dc69a))
* **QueryParamField:** add `clearValue` method ([3eb3fec](https://github.com/knowledgepixels/nanodash/commit/3eb3fec59547f5b56b7d4f058f6e3a7b409aa531))
* refine ViewDisplayMenu — rename to adjust, supersede/derive logic, admin visibility ([0b7362a](https://github.com/knowledgepixels/nanodash/commit/0b7362ae6f7e55d7d084d72738b464b88e57ed75))
* replace "^" source link on view displays with dropdown menu ([#364](https://github.com/knowledgepixels/nanodash/issues/364)) ([4eb8211](https://github.com/knowledgepixels/nanodash/commit/4eb821179550a7413071aad0ac074f5e79109a65))

### Dependency updates

* **core-deps:** org.apache.commons:commons-exec dependency ([baff5ae](https://github.com/knowledgepixels/nanodash/commit/baff5ae2978f453981fc29d659228e0fa8fb686d))

### Bug Fixes

* **AbstractResourceWithProfile, MaintainedResourceRepository, Space:** enhance concurrency issues with volatile fields and ConcurrentHashMap ([009aa96](https://github.com/knowledgepixels/nanodash/commit/009aa9608709ce921cb9e02997f2540d68ce6f1d))
* add 30s timeout to thread.join() in Space.ensureInitialized() ([882917a](https://github.com/knowledgepixels/nanodash/commit/882917a930fcaee499f0ca6311117e945485cfcc))
* add 30s timeout to thread.join() in Space.ensureInitialized() ([dc08c53](https://github.com/knowledgepixels/nanodash/commit/dc08c53b7756b814bb402bd7ad8696dd11395b94))
* **css:** align ViewDisplayMenu button with view display buttons ([344684b](https://github.com/knowledgepixels/nanodash/commit/344684b5b7e9020fe72197ee868a7ca87e419d70))
* **css:** anchor view-selector to top of paneltitlerow ([4d14ff2](https://github.com/knowledgepixels/nanodash/commit/4d14ff2ac2f2b2993ee0f4aef16a99a2f29be70e))
* **css:** correct ViewDisplayMenu alignment in paneltitlerow and view-selector ([abd1d02](https://github.com/knowledgepixels/nanodash/commit/abd1d026f985ab99312705683b342a8cc8d02493))
* **css:** fix row-section stripe background on narrow/mobile screens ([552332b](https://github.com/knowledgepixels/nanodash/commit/552332bff8c9c0ed9269c7ab04572023ae8090af))
* **css:** fix row-section stripe background on narrow/mobile screens ([aed8072](https://github.com/knowledgepixels/nanodash/commit/aed8072180b908c8f38e3a21a2a5a23047ebed08))
* **css:** isolate paneltitlerow margin-top rule from NanopubSet view-selector ([823812c](https://github.com/knowledgepixels/nanodash/commit/823812c4755ab940988ba1e2d7050fffa2c671c3))
* **css:** prevent view-selector span rule from unhiding actionmenu-content ([94b5acc](https://github.com/knowledgepixels/nanodash/commit/94b5acc43b04adaf39249152895076d50d53556a))
* **ExternalLinkWithActionsPanel:** add SourceNanopub component as part of the component (hidden by default) ([03b9e6c](https://github.com/knowledgepixels/nanodash/commit/03b9e6c730bfb2389954a5e9d544320fb976ebe3))
* **ExternalLinkWithActionsPanel:** pass label as parameter to the ExplorePage ([149478c](https://github.com/knowledgepixels/nanodash/commit/149478cc96f203eb9078061320e0bb9836b21aa8))
* **logging:** update error logging to include exception messages ([bf0994e](https://github.com/knowledgepixels/nanodash/commit/bf0994e3c37e0a3afcd287c8f1b194359d144e4d))
* **QueryPage:** clear value of `QueryParamField` before populating to avoid multiple values in textarea after refresh ([a19d3ce](https://github.com/knowledgepixels/nanodash/commit/a19d3ced6d7013067ea31e9c3b16950c75f4729a))
* replace infinite retry loop in forcedGet() with a 60s deadline ([dae84b8](https://github.com/knowledgepixels/nanodash/commit/dae84b8e1dd779eca8efadb47a7cc168d2dd9136))
* replace infinite retry loop in forcedGet() with a 60s deadline ([a656995](https://github.com/knowledgepixels/nanodash/commit/a656995ab786897c01b0df6e7b06006caed11b67))
* set pageResource in async ApiResultComponent paths of list/paragraph builders ([6951bc4](https://github.com/knowledgepixels/nanodash/commit/6951bc4cffda75491f46fd55a6c39328d574f313))
* **SpaceRepository:** replace lock on String with lock on Object for thread safety ([2b58c86](https://github.com/knowledgepixels/nanodash/commit/2b58c8657c756ec159460af3743a8cf6b0ebd4b6))
* **style.css:** increase dimensions of action menu button and adjust margin-top for panel title row ([4d793be](https://github.com/knowledgepixels/nanodash/commit/4d793bec9b05eb84617f0e4b699538dcf2dd5200))
* use JavaScriptHeaderItem instead of StringHeaderItem for Umami ([e6dd3a3](https://github.com/knowledgepixels/nanodash/commit/e6dd3a365ddf7d376e2e10718094db3b2c101abb))
* **user-page:** conditionally show latest nanopubs for unconfigured users ([6215c67](https://github.com/knowledgepixels/nanodash/commit/6215c67abf9e67a76b246f53abcf554bb0068a32))
* **ViewDisplayMenu:** improve action menu labels ([a74c657](https://github.com/knowledgepixels/nanodash/commit/a74c6574239f7d35dc831a0fc7c4b2893b095aa6))

### Documentation

* document Umami analytics configuration in README ([1189a1c](https://github.com/knowledgepixels/nanodash/commit/1189a1c2ee11480983d9d04a232e1850c6e40884))
* update annotations for clarity and consistency ([6b9a8bb](https://github.com/knowledgepixels/nanodash/commit/6b9a8bbdc2bf1a31c161d2f6faacf1d4c57e3b3f))

### Build and continuous integration

* disable Coveralls steps until the service outage is solved (no ETA) ([bcc20f5](https://github.com/knowledgepixels/nanodash/commit/bcc20f5152774035852ea9b48d7c779596db78e1))
* re-enable Coveralls steps in maven test workflow ([1ee98f6](https://github.com/knowledgepixels/nanodash/commit/1ee98f62079b4b01744afe33599706a16602384d))
* re-enable Coveralls steps in maven test workflow ([a8c4b4a](https://github.com/knowledgepixels/nanodash/commit/a8c4b4a77df87ae16df7b3119a0bc548b3c18c9b))

### General maintenance

* add `.env` to ignore list ([4aa47d7](https://github.com/knowledgepixels/nanodash/commit/4aa47d7210384c59db84641dc1965aae0b6a80c2))
* add `SpaceFactory` for creating Space instances from API responses ([23739b4](https://github.com/knowledgepixels/nanodash/commit/23739b483cca7b48882db12ffbf1296f9577f334))
* add SpaceRepository class for managing spaces in memory ([6b507ee](https://github.com/knowledgepixels/nanodash/commit/6b507ee8150e905257781bc736208e2835f5a8db))
* cleaning code ([ad4e589](https://github.com/knowledgepixels/nanodash/commit/ad4e58967c716504af515faa9e00f7fa15bad7c9))
* **domain:** add domain model package ([adbf5d7](https://github.com/knowledgepixels/nanodash/commit/adbf5d76c4b4deb013f45615525ad259e0584c17))
* **domain:** add ResourceWithProfile interface ([772e7f4](https://github.com/knowledgepixels/nanodash/commit/772e7f49a1b133d91200ff2563f26770132879a4))
* **domain:** define ResourceWithProfile interface with essential methods ([4c917e9](https://github.com/knowledgepixels/nanodash/commit/4c917e940cb57ca47c5ecaf29c349afde1429060))
* **ExploreDisplayMenu:** add component for explore menu ([349de4a](https://github.com/knowledgepixels/nanodash/commit/349de4ac8c36e48387d2c737fae6a381b6335070))
* introduce `MaintainedResourceFactory` and `MaintainedResourceRepository` for managing maintained resources ([82ac53e](https://github.com/knowledgepixels/nanodash/commit/82ac53e7fc45100b0ea33194c2ef9010a628b712))
* **MaintainedResourceFactory:** enhance resource management with getOrCreate and removeStale methods ([34e8261](https://github.com/knowledgepixels/nanodash/commit/34e8261b8795f23c8b77a2188d719c28f5670681))
* **NanopubAction:** improve logging messages ([8a28016](https://github.com/knowledgepixels/nanodash/commit/8a280160c91ff1c45811d0e06f0b6dd5773f7bf7))
* **release:** 4.14.0 [skip ci] ([06a40ee](https://github.com/knowledgepixels/nanodash/commit/06a40ee34e2ca42579ef79b67872ad0849851d75))
* setting next snapshot version [skip ci] ([07b67c7](https://github.com/knowledgepixels/nanodash/commit/07b67c76deca451ac7ac369e5530d7685234e98a))
* setting next snapshot version [skip ci] ([5842f89](https://github.com/knowledgepixels/nanodash/commit/5842f8914da662d7583ce900bf6f14f91d953859))
* Update CSS link version ([6067596](https://github.com/knowledgepixels/nanodash/commit/60675966f75a40600794d9490e1644dd2d0f1ac4))

### Refactoring

* **AbstractResourceWithProfile:** enhance instance management and logging ([15aeb67](https://github.com/knowledgepixels/nanodash/commit/15aeb676a45053ad1fd3078538eac182831cb086))
* **domain:** rename old ResourceWithProfile class to AbstractResourceWithProfile and update references ([6c25212](https://github.com/knowledgepixels/nanodash/commit/6c25212d56e272b2205f953ef6f28d6d5e938d1f))
* **domain:** update AbstractResourceWithProfile and related classes ([6652db4](https://github.com/knowledgepixels/nanodash/commit/6652db408dcdfb550019819ccdab5ca386e314a6))
* **IndividualAgent:** relocate to domain package ([81861aa](https://github.com/knowledgepixels/nanodash/commit/81861aa0e093bf5926d3b2c22fded24ce4cedca5))
* **MaintainedResourceRepository, SpaceRepository:** streamline resource refresh logic and remove stale entries ([ffeaf24](https://github.com/knowledgepixels/nanodash/commit/ffeaf246d0479090e97706b986623a6a0b87f69d))
* **MaintainedResourceRepository:** convert static fields and methods to instance variables and methods ([44937c8](https://github.com/knowledgepixels/nanodash/commit/44937c8ff96064594f4674edc5a74df6c51f63ec))
* **menu:** add a `...component.menu` package and move all the menu components in there ([e36586c](https://github.com/knowledgepixels/nanodash/commit/e36586c9fec208b0cfc360502338dc72c1b27409))
* relocate `Project`, `User`, and `UserData` to domain package ([10d2b59](https://github.com/knowledgepixels/nanodash/commit/10d2b597d365abdaa28013a36d54270c1447d497))
* replace add view button implementation with `AddViewDisplayButton` ([d4f274b](https://github.com/knowledgepixels/nanodash/commit/d4f274b5b324ce4b84d7b79b4e9216eadac9fa8d))
* replace direct Space access with SpaceRepository methods in ExplorePage, NanodashLink, PreviewPage, ProjectPage, PublishForm, and ResourcePartPage ([7a2762b](https://github.com/knowledgepixels/nanodash/commit/7a2762b4382503a79adb5bb20ab7782e2b727886))
* replace links with `ExternalLinkWithActionsPanel` component ([f48e3db](https://github.com/knowledgepixels/nanodash/commit/f48e3db6edc6220967e765d7e2b69d5abc009ddd))
* replace MaintainedResource access and creation with MaintainedResourceRepository and MaintainedResourceFactory ([7ed7d0e](https://github.com/knowledgepixels/nanodash/commit/7ed7d0edcf9b139be327344f023dcbfd04e53208))
* replace User references with IndividualAgent for consistency ([afa2a08](https://github.com/knowledgepixels/nanodash/commit/afa2a0826eaf9c0a2c8cca7d9232995c9b78f975))
* **Space:** replace direct Space access with SpaceRepository methods ([8cce67d](https://github.com/knowledgepixels/nanodash/commit/8cce67d9db16a28a06fae71ff9a7153f86f0fa0d))
* update AbstractResourceWithProfile to use a final instances map and utilize SpaceFactory for Space creation ([508821e](https://github.com/knowledgepixels/nanodash/commit/508821ef7250d9f7ab1dd4e8ab3e7ad66aac83f0))
* **UserPage:** clean up imports ([3d3b286](https://github.com/knowledgepixels/nanodash/commit/3d3b286fd413d46acec8ebaebdd2b59d33af97e6))
* **Utils:** replace EnvironmentUtils with System.getenv for value retrieval ([124f4c9](https://github.com/knowledgepixels/nanodash/commit/124f4c97a0ce838bf3879ac7cc54a940921fd164))
* **ViewDisplayMenu:** extend new component BaseDisplayMenu ([a3c9436](https://github.com/knowledgepixels/nanodash/commit/a3c9436f495ed56ec6213ea0d5a5b30dac38a213))

## [4.14.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.13.1...nanodash-4.14.0) (2026-02-27)

### Features

* Add template form preview on PreviewPage for assertion templates ([86f347c](https://github.com/knowledgepixels/nanodash/commit/86f347c1b430baddda1f2142224adcb6380f1a63))
* **QueryResultNanopubSet:** add functionality to control title visibility ([dd9e02c](https://github.com/knowledgepixels/nanodash/commit/dd9e02cac0df9f5caf7a26a19a6f33d6e803bf9d))
* Use different custom "display view" templates per page type ([cffb1c7](https://github.com/knowledgepixels/nanodash/commit/cffb1c7b8dbab235bb957f10a2013b7d26fca56b))
* **WicketApplication:** implement nanopub published event listener registration and notification ([e9796f5](https://github.com/knowledgepixels/nanodash/commit/e9796f5e4165d797963b2b30d958ed89a640bdda))
* **WicketApplication:** update nanopub published event handling to use listener pattern ([fee3105](https://github.com/knowledgepixels/nanodash/commit/fee31054f147ef6573f655d6114b2b45d594474a))

### Bug Fixes

* list/grid view selectors working when async loaded ([ef33651](https://github.com/knowledgepixels/nanodash/commit/ef336515accfdb30dc30f0c14baa5486cdcdd866))
* **UserPage:** adjust margin for 'Show Full Channel' button ([e803110](https://github.com/knowledgepixels/nanodash/commit/e8031109166b1ee60128ab8738abb6e7059c2021))

### Documentation

* Update README; add new demo video link ([37b1f75](https://github.com/knowledgepixels/nanodash/commit/37b1f7535f03554b6a0d987c500b263f0d43eaa5))
* Work on mock-up ([aab1126](https://github.com/knowledgepixels/nanodash/commit/aab1126a82c21d3896976486349f8345855f292e))

### Tests

* **ApiCache:** add `retrieveResponseSync` unit tests for fresh cached response ([c31553a](https://github.com/knowledgepixels/nanodash/commit/c31553aed97e10520af39cc293d0c9bbce60ed54))
* **ApiCache:** add unit test for `retrieveResponseSync` with forced flag ([a5af699](https://github.com/knowledgepixels/nanodash/commit/a5af699b26351759f7415825fe353c11c19d035e))
* **ApiCache:** add unit tests for `clearCache` method with various scenarios ([0855cd2](https://github.com/knowledgepixels/nanodash/commit/0855cd2aa9f439a441d2521835d7598d9c7059e9))
* **ApiCache:** add unit tests for `isRunning` method with various scenarios ([f371d09](https://github.com/knowledgepixels/nanodash/commit/f371d099489977252a0dab8fb2700710f9a644e8))
* **ApiCache:** add unit tests for `retrieveResponseSync` method and minor changes ([4f448b0](https://github.com/knowledgepixels/nanodash/commit/4f448b0c26e32306ef63faef9c8c31943d4018f0))
* **ApiCache:** refactor tests to use MockitoExtension and simplify setup ([7ffc7a8](https://github.com/knowledgepixels/nanodash/commit/7ffc7a8e9e08be9044b172caec78847bdfaab70a))
* **deps:** add org.mockito:mockito-junit-jupiter dependency to v5.21.0 ([bf1645f](https://github.com/knowledgepixels/nanodash/commit/bf1645f0590f7c0add615240347d584c120c15f4))

### General maintenance

* **ApiCache:** add validation on `waitMillis` parameter for clearing cache (negative values not allowed) ([7149100](https://github.com/knowledgepixels/nanodash/commit/7149100b08b5d1d85751fe82974e388cc1bc426c))
* enhance logging for values retrieval from environment variables ([92f120f](https://github.com/knowledgepixels/nanodash/commit/92f120fcac0acdf4cdaa4324b8e1c7af0891ab4e))
* **events:** add NanopubPublishedListener interface ([494cafc](https://github.com/knowledgepixels/nanodash/commit/494cafc0b07c7a6ba57b7ca20edddfa6e76ede4f))
* **events:** add NanopubPublishedPublisher interface ([82be6a5](https://github.com/knowledgepixels/nanodash/commit/82be6a561eee67333d00b11de0bbf997ec564798))
* **ListPage:** add default "np_" parameters ([832a7d1](https://github.com/knowledgepixels/nanodash/commit/832a7d11403cabb4c481d39aec7000cbd1bb39c5))
* **ListPage:** replace nanopubs list with QueryResultNanopubSet ([83cb1b3](https://github.com/knowledgepixels/nanodash/commit/83cb1b3025cc22c15060af91ae8038664a478d0b))
* **QueryApiAccess:** update GET_FILTERED_NANOPUB_LIST with new query version ([9c47b00](https://github.com/knowledgepixels/nanodash/commit/9c47b00b323192af85f837f8953e2b51ba955b14))
* **QueryResultNanopubSet:** enhance view selector functionality and styling when the title is not shown ([fd3457d](https://github.com/knowledgepixels/nanodash/commit/fd3457dc6e3939604ca404456bba9f9ae935bd6b))
* **QueryResultNanopubSet:** remove unnecessary HTML elements ([0950ddd](https://github.com/knowledgepixels/nanodash/commit/0950ddd0a954bca3bba9f7685149b04b8b5492f3))
* setting next snapshot version [skip ci] ([d4521af](https://github.com/knowledgepixels/nanodash/commit/d4521afd4c5b18adf09dd5b6a312cebd790db5f0))

### Refactoring

* **ApiCache:** improve logging messages and simplify cache handling ([0b8c135](https://github.com/knowledgepixels/nanodash/commit/0b8c135752659358edc387a0d9a22bdb8bc974c7))
* **HomePage, ListPage:** update QueryRef initialization by using queryId defined in View ([e8e9d2a](https://github.com/knowledgepixels/nanodash/commit/e8e9d2ac1b49a4d0e2ed62339cc7bdfe4568fc38))
* **PublishForm:** clean up imports and improve error logging ([82044ed](https://github.com/knowledgepixels/nanodash/commit/82044edb2d7fe7af530af9eb220650f6a8e4d3a7))
* **WicketApplication:** implement NanopubPublishedPublisher interface and enhance event notification ([fc7d39a](https://github.com/knowledgepixels/nanodash/commit/fc7d39a9efe23e4e2a00e5995aa8b79fc58f7c54))

## [4.13.1](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.13.0...nanodash-4.13.1) (2026-02-09)

### Bug Fixes

* Fix broken connector configs ([4a6625f](https://github.com/knowledgepixels/nanodash/commit/4a6625fd679d0240de0ce67a858f16a0808a5f99))

### General maintenance

* setting next snapshot version [skip ci] ([e18f9e8](https://github.com/knowledgepixels/nanodash/commit/e18f9e84b2f8f70ca6eec5798c436855df8726a8))
* Update CSS version links ([32696eb](https://github.com/knowledgepixels/nanodash/commit/32696ebfdd0cf9c6b0bd0c100171559fe0c2f325))

### Style improvements

* Not showing 'contested identity' for now ([fd0d317](https://github.com/knowledgepixels/nanodash/commit/fd0d317526cf085c6ccde548432b643d604840c7))

## [4.13.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.12.0...nanodash-4.13.0) (2026-02-08)

### Features

* add consent checkbox to preview page, require only for publishing ([16572f5](https://github.com/knowledgepixels/nanodash/commit/16572f527e7ac8e37bcac4a19b7ceb4ea2a97c16))
* add Preview button to review nanopubs before publishing ([6df8cc4](https://github.com/knowledgepixels/nanodash/commit/6df8cc4aae03ce729ad61108c448f87f4a519c43))

### Bug Fixes

* hide action menu on preview page ([9bb7c7b](https://github.com/knowledgepixels/nanodash/commit/9bb7c7b26763b2a982b6f67d74746ae6ac47e260))
* **QueryResultNanopubSet:** remove unnecessary class attribute from markup ([3a34f41](https://github.com/knowledgepixels/nanodash/commit/3a34f41c52987b86e5a1efabf5ec3636b918b430))
* **QueryResultNanopubSet:** remove unnecessary class attribute from markup in HomePage and QueryResultNanopubSet ([1e80198](https://github.com/knowledgepixels/nanodash/commit/1e801983712a6cd919a93db1921bf93e53be830b))
* **style:** add padding to flex-container and adjust border for nanopub-item component ([845e011](https://github.com/knowledgepixels/nanodash/commit/845e011c52afa23106aabfacc5c8936282d985ce))
* **style:** use light style for Preview and Discard buttons ([febb69d](https://github.com/knowledgepixels/nanodash/commit/febb69d65dd284fc2d6d578a5ce39fe851fc4eba))

### General maintenance

* setting next snapshot version [skip ci] ([93b4d79](https://github.com/knowledgepixels/nanodash/commit/93b4d7966979ba2cc808573cec49db3c9e67b677))
* **SourceNanopub:** add component for linking to source nanopublication ([8f8b731](https://github.com/knowledgepixels/nanodash/commit/8f8b7315cb4be983833972361a11c97ac254068f))
* Update CSS and logo.svg links ([77f7017](https://github.com/knowledgepixels/nanodash/commit/77f7017b23306ab5e163c9bbce2ece3cfda49797))

### Style improvements

* add headings to publish/preview forms and reorder buttons ([1e4db9a](https://github.com/knowledgepixels/nanodash/commit/1e4db9a45bc67d6aecba63ff4caec64fe1bf44be))

### Refactoring

* update nanopub link components to use SourceNanopub ([28f6dc6](https://github.com/knowledgepixels/nanodash/commit/28f6dc626a4cfd190c01840611f3c9a8838206d4))
* use nanopub URI as preview page id instead of random UUID ([028214c](https://github.com/knowledgepixels/nanodash/commit/028214c754e64623ca58e28dc73caba1004c5fed))

## [4.12.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.11.0...nanodash-4.12.0) (2026-02-04)

### Features

* Add filter fields to views to User and Query pages ([27b6730](https://github.com/knowledgepixels/nanodash/commit/27b673025ed832f6d8dfe6bb6d720650eb45ea1d))
* Consistently show software agent icon in lists ([06e0232](https://github.com/knowledgepixels/nanodash/commit/06e02325ddc252d82ef28e887dd0ddf0685ad106))
* **KPXL_TERMS:** add ITEM_LIST_VIEW to supported view types ([9eed027](https://github.com/knowledgepixels/nanodash/commit/9eed027a4e46a9df4a5cba99faff12699456d7da))
* **KPXL_TERMS:** add NANOPUB_SET_VIEW constant for Nanopublication Set view type ([f47d1e0](https://github.com/knowledgepixels/nanodash/commit/f47d1e0bb534ab4868b1dbdb4f16edee5c668c0d))
* **NanodashSession:** change default NanopubResults view mode from GRID to LIST ([71f0268](https://github.com/knowledgepixels/nanodash/commit/71f026870b6194380cf155abe7bc89dca20e82ec))
* **ProfiledResource:** add default view display for latest nanopubs in user profiles ([789d83f](https://github.com/knowledgepixels/nanodash/commit/789d83fc661893d886862058c86d240b88ad7b66))
* **QueryResultNanopubSet:** add component for displaying NanopubResults list/grid as a View ([329351c](https://github.com/knowledgepixels/nanodash/commit/329351c9825c3bd25d52e333802b79e422f31c48))
* Recognize software agents ([c609f7e](https://github.com/knowledgepixels/nanodash/commit/c609f7e50670b541c3ff39312261a6373d93639e))
* Redirect directly to context page after publishing ([7f397c6](https://github.com/knowledgepixels/nanodash/commit/7f397c665375597e30495f76345d2baf4484fa62))
* Redirect to part-pages after publication ([cade9f0](https://github.com/knowledgepixels/nanodash/commit/cade9f0dbe9488061048efe7d4527641888f1394))
* Remove Spaces component on user page ([cacdb17](https://github.com/knowledgepixels/nanodash/commit/cacdb17a4ea369cfc8682de74e976849078f14eb))
* **ResourceView:** add support for NANOPUB_SET_VIEW and improve view type validation ([5642e0a](https://github.com/knowledgepixels/nanodash/commit/5642e0a0e1c6ddd31a8b83dd4c33dc5a23505cea))
* Show human users and software agents separately ([122edca](https://github.com/knowledgepixels/nanodash/commit/122edca1dcf992aabb0ff1e3dd8a6e795a61a011))
* Support part-pages for user profiles ([e0ab8d2](https://github.com/knowledgepixels/nanodash/commit/e0ab8d2ce237519443d711595124c73c673b9d49))
* **ViewList:** implement NANOPUB_SET_VIEW handling in view list ([4eb0ef5](https://github.com/knowledgepixels/nanodash/commit/4eb0ef577551deb7b8d73d77ff50dd504e54615e))

### Dependency updates

* **core-deps:** update com.googlecode.owasp-java-html-sanitizer:owasp-java-html-sanitizer dependency to v20260102.1 ([880a6a1](https://github.com/knowledgepixels/nanodash/commit/880a6a18cce15cc7f06c2006b5c8829325666771))
* **core-deps:** Update nanopub dependency ([a2302f0](https://github.com/knowledgepixels/nanodash/commit/a2302f0b568cd5e9f1c3604f28bb7d06132a603b))
* **deps:** Update commons-exec dependency ([6485954](https://github.com/knowledgepixels/nanodash/commit/64859546807d3f9f9dd08c83a07d15548f489e06))
* **deps:** Update commons-text dependency ([5d739b7](https://github.com/knowledgepixels/nanodash/commit/5d739b70d86da084d213bb4344681a8afc94afad))
* **deps:** update dependency maven to v3.9.12 ([377933d](https://github.com/knowledgepixels/nanodash/commit/377933d0dfbd9e0db19e1bd9f9ee52f86d766ee0))
* **deps:** Update jackson-dataformat-yaml dependency ([3c5fae1](https://github.com/knowledgepixels/nanodash/commit/3c5fae1a7ac116bd5c624ec04700299aef903eb5))
* **deps:** Update junit-jupiter dependency ([fcf9afb](https://github.com/knowledgepixels/nanodash/commit/fcf9afb0a8fb9d31b72cb26e55d28e6f24285000))
* **deps:** Update mockito-core dependency ([aa28102](https://github.com/knowledgepixels/nanodash/commit/aa28102955b2d18e1adf1877499cc9009a8227eb))

### Bug Fixes

* Compile errors when run through script resolved ([66c29af](https://github.com/knowledgepixels/nanodash/commit/66c29af36dfaa14d64dff920a9befecbb2e4c958))
* **GrlcQuery:** update `get` method to use `QueryApiAccess` for query ID retrieval from QueryRef ([af612e7](https://github.com/knowledgepixels/nanodash/commit/af612e7f5d6263c568ab36173796eab9fd5fcf3c))
* **HomePage:** add missing 'view' section and update HTML structure ([a615fa0](https://github.com/knowledgepixels/nanodash/commit/a615fa0e1adb52760b4b93b057d6a88ecdd9fab7))
* **ListPage:** update params injection to accommodate new query syntax and enforce single 'type' parameter ([7d2d5b9](https://github.com/knowledgepixels/nanodash/commit/7d2d5b9eedd45d63345d1c0438f779cfc59c05cc))
* Only local default values in repeated statements get numbers ([ea2474c](https://github.com/knowledgepixels/nanodash/commit/ea2474ce2769eb26a36ef4f53a17ad5f402b78be))
* remove external container from `UserPage` views list ([c56aaeb](https://github.com/knowledgepixels/nanodash/commit/c56aaeb5416c1cbc3654027fde7001d4b8901d76))
* Removing and re-adding repeated statements works with defaults ([8e5f775](https://github.com/knowledgepixels/nanodash/commit/8e5f7757dcc0a6175ba6bcb9b633d73518f687b7))
* **style:** remove unnecessary margin from table border styling ([ac4451e](https://github.com/knowledgepixels/nanodash/commit/ac4451e403c13fccfb81e7148b70be5b20d3224d))
* Transform some remaining query names to query IDs ([4d88674](https://github.com/knowledgepixels/nanodash/commit/4d88674234cc1c8aa7538d527dacbd3c88c4c378))
* User pages AJAX loading works again (without 'wicket:container') ([8552497](https://github.com/knowledgepixels/nanodash/commit/8552497fca8dec1df8f45d91c9d502507bc65452))
* **UserPage:** group profile and channel links into a single paragraph ([e9c7ccc](https://github.com/knowledgepixels/nanodash/commit/e9c7ccc66262a60dd5a1e93f06bebf16a667bdc6))
* **ViewList:** add error message when the view type is not supported ([587155c](https://github.com/knowledgepixels/nanodash/commit/587155ca9e9d6e4cd2eafb302cfc0061f353226e))

### Tests

* **GrlcQuery:** add test for retrieving query ID from QueryRef ([8479c2c](https://github.com/knowledgepixels/nanodash/commit/8479c2c440de2d294c7fecc1b0c2e64d56a76ef7))

### General maintenance

* **HomePage:** replace "top creators" and "get started templates" sections to use `View`s and `ViewDisplay` ([835cb34](https://github.com/knowledgepixels/nanodash/commit/835cb34a76f16c76e25623ede7f19bc0396b71c2))
* move 'Show Full Channel' button from QueryResultNanopubSet to UserPage ([73d8900](https://github.com/knowledgepixels/nanodash/commit/73d89009dcf7d4287b52511b34214ee9d3068321))
* **QueryApiAccess:** update nanopub list API endpoint `get-filtered-nanopub-list` ([151a74e](https://github.com/knowledgepixels/nanodash/commit/151a74e30f10493ccfbd08572a5ff93bcf418a97))
* **QueryResultNanopubSet:** enhance UI with title and navigation links, improve component population ([feb44e9](https://github.com/knowledgepixels/nanodash/commit/feb44e90c615ae8644e590014c9c09a394e56923))
* **QueryResultNanopubSet:** enhance view selector layout and styling for improved usability ([4a5d184](https://github.com/knowledgepixels/nanodash/commit/4a5d18424a6d8f21daf779afeda6860aa6876ec1))
* setting next snapshot version [skip ci] ([c71f875](https://github.com/knowledgepixels/nanodash/commit/c71f8757db0f6debbdccd47047c241f53aee7223))
* Update CSS link version ([2c507ba](https://github.com/knowledgepixels/nanodash/commit/2c507ba1db92f4ce355f328c5d27ea01206cc912))

### Style improvements

* Add small home page footer ([280c347](https://github.com/knowledgepixels/nanodash/commit/280c34706fb6658410c25f8542608fb901c20b24))
* Align padding of user/bot lists ([749c793](https://github.com/knowledgepixels/nanodash/commit/749c7933597e5551670f2bb1800962b54d39bc02))
* Remove "beta" from logo and "by Knowledge Pixels" link ([f6fd2c5](https://github.com/knowledgepixels/nanodash/commit/f6fd2c5e2e278c1380aa8de114f678996dd8a40d))
* Simplify user page headings ([4d2263a](https://github.com/knowledgepixels/nanodash/commit/4d2263a1d54bf24f1cb1c2441011d4c9db191929))

### Refactoring

* Only use full query ID instead of query name ([17fd854](https://github.com/knowledgepixels/nanodash/commit/17fd8549f0f3687ecc126b4d713c32fa292b9da2))
* rename `ProfiledResource` to `ResourceWithProfile` and update references ([4f6de07](https://github.com/knowledgepixels/nanodash/commit/4f6de07bbb294e70fae1560217e5d93bdfb7325c))
* rename `ResourceView` to `View` and update references ([196b153](https://github.com/knowledgepixels/nanodash/commit/196b1534b65176ee420f680338d1331999367396))
* **ViewList:** improve HTML structure and update logging format for error messages ([e4a297d](https://github.com/knowledgepixels/nanodash/commit/e4a297d1978898061d1d379be931f3360ab03aa7))

## [4.11.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.10.0...nanodash-4.11.0) (2026-01-28)

### Features

* show label for profiled resources filled into form ([63ace79](https://github.com/knowledgepixels/nanodash/commit/63ace79c7fb1f6fb04a426b62e5efc727a3c5fa2))
* Support for "advanced" statements, hidden in collapsed view ([0171112](https://github.com/knowledgepixels/nanodash/commit/01711127e3ffa680cfc6af1f72ebc2d7d11c1c5b))
* **Template:** Allow for redundant group statement links ([008c4fa](https://github.com/knowledgepixels/nanodash/commit/008c4faad2309b322e3eb84f4e819061c0ce5252))

### General maintenance

* setting next snapshot version [skip ci] ([3e0cf3a](https://github.com/knowledgepixels/nanodash/commit/3e0cf3a39ed6de35b7649a5b7fdd4e1c168e3628))
* Update CSS link version ([474a8d5](https://github.com/knowledgepixels/nanodash/commit/474a8d5423899c98daa1881ab4936473507b53d0))

### Style improvements

* Adjust component width after expand/collapse ([9d5fefb](https://github.com/knowledgepixels/nanodash/commit/9d5fefb2a61c4542d4f8ef029701790b5bf8a3aa))
* Adjust labels for expand/collapse forms ([72009af](https://github.com/knowledgepixels/nanodash/commit/72009afd9b7cc309e9a62f952fb2c5f6bb92b473))
* Hide 'collapse-content' when empty ([9c4a047](https://github.com/knowledgepixels/nanodash/commit/9c4a0479762b51e43214e22b3d2db0eeffa0ea79))

## [4.10.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.9.0...nanodash-4.10.0) (2026-01-26)

### Features

* **PublishForm:** Show simple view with toggle for full view ([0195add](https://github.com/knowledgepixels/nanodash/commit/0195add2a6441e44acbcb8bf006861926c04e308))

### Bug Fixes

* Prevent pages from prematurely be discarded from the page store ([9f77daf](https://github.com/knowledgepixels/nanodash/commit/9f77dafac8e55929b93f8a79fe6a1ff095afc6e3))

### General maintenance

* Make consent box text more concise and clearer ([99fc4a3](https://github.com/knowledgepixels/nanodash/commit/99fc4a353c8f1e28b8c2369177345a0d40ce7066))
* setting next snapshot version [skip ci] ([53c81bb](https://github.com/knowledgepixels/nanodash/commit/53c81bb436898227c8e72c209b06e45a186b0607))
* Update CSS version links ([1a981df](https://github.com/knowledgepixels/nanodash/commit/1a981df7d30d315c3f47d56e23b38800aa3db32b))

### Style improvements

* Add "advanced" CSS class so we can later hide when needed ([b78ed2d](https://github.com/knowledgepixels/nanodash/commit/b78ed2d0447ca2c3930d8b3493289f52fa53a336))
* Deactivate namespace display on publish form for simplicity ([1923302](https://github.com/knowledgepixels/nanodash/commit/1923302abf850a067d71fb51f1ef37fd4144e631))
* Remove title for publish form ([a694b09](https://github.com/knowledgepixels/nanodash/commit/a694b09ccafd64fb3f891d6db215492b279ea141))

## [4.9.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.8.1...nanodash-4.9.0) (2026-01-21)

### Features

* **QueryPage:** Reactivate YasGUI link with auto-exec-blocker ([4f3d962](https://github.com/knowledgepixels/nanodash/commit/4f3d96200dd887b20dadb1c0d66cd642625a65b4))

### General maintenance

* Add bot icon (not yet used) ([0d54735](https://github.com/knowledgepixels/nanodash/commit/0d5473535c6fb5f4af465b3568c7f5f5a2df8c5a))
* setting next snapshot version [skip ci] ([4f3689b](https://github.com/knowledgepixels/nanodash/commit/4f3689be2cb3d2066e65dce17549b8e4d4493854))

## [4.8.1](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.8.0...nanodash-4.8.1) (2026-01-15)

### Bug Fixes

* **ValueFiller:** Apply transform to embedded URIs ([444d571](https://github.com/knowledgepixels/nanodash/commit/444d5713b5c3062fedd3f29e21c53202bb7d72ae))

### General maintenance

* add .vscode to .gitignore ([d393434](https://github.com/knowledgepixels/nanodash/commit/d3934349db4a793a15fc4b2e87762803b2ec2224))
* setting next snapshot version [skip ci] ([6400e96](https://github.com/knowledgepixels/nanodash/commit/6400e96306a73661314ff4ad6c1314f5921f95b7))

## [4.8.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.7.0...nanodash-4.8.0) (2026-01-14)

### Features

* **QueryResultTable:** Add result filtering textfield ([35eecfc](https://github.com/knowledgepixels/nanodash/commit/35eecfcf7da28b4397dd9a954b19f66208e684f6))

### Bug Fixes

* **AjaxZonedDateTimePicker:** Avoid NullPointerException when optional ([35f6e62](https://github.com/knowledgepixels/nanodash/commit/35f6e6214b7a1358651439faf2f36af42e844924))
* **MaintainedResource:** Fix sync problem in ensureLoaded ([0bd3618](https://github.com/knowledgepixels/nanodash/commit/0bd36189a3a90fcac17f8db7f59855b5d26a365e))

### General maintenance

* setting next snapshot version [skip ci] ([a1c0e00](https://github.com/knowledgepixels/nanodash/commit/a1c0e004f44866bc5c46bfa8b887d232f0a3a317))

## [4.7.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.6.1...nanodash-4.7.0) (2026-01-13)

### Features

* **SearchPage:** Basic search covers all literals ([ec4b1bd](https://github.com/knowledgepixels/nanodash/commit/ec4b1bdd04a9ee34c1db501e690e73034e28a1c5))

### Bug Fixes

* **QueryPage:** Enforce full-ID to ensure OpenAPI links work ([e037aaa](https://github.com/knowledgepixels/nanodash/commit/e037aaabfbac9d0a2fbf59b71514d68d5333aa71))
* **SearchPage:** Search page tampered with cached list ([acdebe6](https://github.com/knowledgepixels/nanodash/commit/acdebe64035364204544e9adfe194b00430e85a9))
* Some log messages failed to show ([1cd30f9](https://github.com/knowledgepixels/nanodash/commit/1cd30f9399ea080bbc1969be06f41d3a9b76b059))

### General maintenance

* setting next snapshot version [skip ci] ([cf694df](https://github.com/knowledgepixels/nanodash/commit/cf694dfe56fdbe1f11fa1c00fc9147935c2b8d0a))

## [4.6.1](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.6.0...nanodash-4.6.1) (2026-01-12)

### Bug Fixes

* **ViewDisplay:** Avoid breaking page for invalid view display ([d458d26](https://github.com/knowledgepixels/nanodash/commit/d458d2611d58f42b5684d10545672d6d2caf2878))

### General maintenance

* Add nohup.out to .gitignore ([7d679f2](https://github.com/knowledgepixels/nanodash/commit/7d679f2d5d962cd8ba5d407b0f8289f77a403cd7))
* setting next snapshot version [skip ci] ([75a12da](https://github.com/knowledgepixels/nanodash/commit/75a12dad21b1db0920897af066392fdf1be89d90))
* Update CSS version link ([9815864](https://github.com/knowledgepixels/nanodash/commit/9815864eae259ae8a58d3688eb0b5ad5a2cedb21))

## [4.6.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.5.2...nanodash-4.6.0) (2026-01-06)

### Features

* **LookupApis:** Update to latest ror.org API version ([9868a81](https://github.com/knowledgepixels/nanodash/commit/9868a81d20e0e1a9a00c5da56a3a426128f76f34))
* **QueryResultPlainParagraph:** Show source links of elements ([be7bda7](https://github.com/knowledgepixels/nanodash/commit/be7bda791fb30ca47a29742fcef4060443bb8c99))
* **QueryResultPlainParagraph:** Support view buttons/actions ([2337c49](https://github.com/knowledgepixels/nanodash/commit/2337c4971ada224f3da7ea8dd43844d62d235eb5))
* **QueryResultPlanParagraph:** Add proper titles and fix earlier commit ([d340def](https://github.com/knowledgepixels/nanodash/commit/d340deff2a032c013b2d2895fd62e0825a6dceb7))

### General maintenance

* setting next snapshot version [skip ci] ([52b0047](https://github.com/knowledgepixels/nanodash/commit/52b00470c5d40a93c8b429c4af513b0852f5f10f))

### Refactoring

* remove unused imports ([9a7754f](https://github.com/knowledgepixels/nanodash/commit/9a7754f5f1f580394e6300a0adf43ef793c04c51))

## [4.5.2](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.5.1...nanodash-4.5.2) (2025-12-18)

### Bug Fixes

* **ResourcePartPage:** Synchronous retrieval of definition ([deae9e0](https://github.com/knowledgepixels/nanodash/commit/deae9e05fbe2a9a8691688bf306c17d5c0d01d70))
* **Space:** Leaking Space objects fixed ([f28b782](https://github.com/knowledgepixels/nanodash/commit/f28b7829847eb74c701cbbdc5f59c71ab5c6de75))

### General maintenance

* setting next snapshot version [skip ci] ([c40515e](https://github.com/knowledgepixels/nanodash/commit/c40515eec11ce732ba1da131a1aaab06c362dea9))

## [4.5.1](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.5.0...nanodash-4.5.1) (2025-12-17)

### Bug Fixes

* Use API result cache for all requests ([e662f50](https://github.com/knowledgepixels/nanodash/commit/e662f50621f58719f0c4df8c7262d5f56b50013c))

### Build and continuous integration

* **deps:** update actions/checkout action to v5.0.1 ([003da6c](https://github.com/knowledgepixels/nanodash/commit/003da6c920038b80d137b6ac866777ea4cef613e))
* **deps:** update actions/setup-java action to v5.1.0 ([563c30d](https://github.com/knowledgepixels/nanodash/commit/563c30d501e3a20d380350791a044566eb3ed469))

### General maintenance

* setting next snapshot version [skip ci] ([929b979](https://github.com/knowledgepixels/nanodash/commit/929b979735488e66fb702230fcb8552d53e89687))

## [4.5.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.4.0...nanodash-4.5.0) (2025-12-16)

### Features

* Add simple script for stress-testing ([45a4847](https://github.com/knowledgepixels/nanodash/commit/45a4847cb1518c7b01925b9b6ea68741af440e57))
* add support for PLAIN_PARAGRAPH_VIEW in resource display logic ([a0ba42c](https://github.com/knowledgepixels/nanodash/commit/a0ba42c85ef240ef9c7f6de635413ff402636994))
* Make use of template-version=latest in more places ([c20c94c](https://github.com/knowledgepixels/nanodash/commit/c20c94c1b51e3abc3905fa0c37268460b6ebdea6))
* **QueryResultPlainParagraph:** use ListView for allowing multi paragraphs view ([3d82328](https://github.com/knowledgepixels/nanodash/commit/3d82328254b5e48c009b7999da82359dc9db17cf))
* Support for OpenAIRE Graph lookup ([39c0371](https://github.com/knowledgepixels/nanodash/commit/39c03710e870858ed22da0f5cd1e3424dbc4eba5))

### Dependency updates

* **deps:** Update nanopub dependency ([1bf4857](https://github.com/knowledgepixels/nanodash/commit/1bf48575c071187b61dbd0121c2bd29f99541211))

### Bug Fixes

* **QueryResultPlainParagraph:** update title header from h2 to h3 ([c35eff5](https://github.com/knowledgepixels/nanodash/commit/c35eff5f32d54d2568f20c39c04a39c16a3c3768))
* **Space:** Synchronize ensureLoaded wait code ([feab842](https://github.com/knowledgepixels/nanodash/commit/feab842deece800e2a65c3d0bc61231f47bba0a3))

### Tests

* **ProfiledResource:** add unit tests ([dc2c16a](https://github.com/knowledgepixels/nanodash/commit/dc2c16a78ef7558a20df90ea9064ec6ab6e9a0eb))

### General maintenance

* **KPXL_TERMS:** add IRI for PlainParagraphView ([65af494](https://github.com/knowledgepixels/nanodash/commit/65af494ca64ff9ec25945fe44bbcf0e040b84cc5))
* **QueryResultPlainParagraph:** add component for displaying query results in plain paragraph format ([960e3e5](https://github.com/knowledgepixels/nanodash/commit/960e3e506d3335031f053379bee1e6c0e2cf49a3))
* **QueryResultPlainParagraphBuilder:** add builder for QueryResultPlainParagraph component ([3d59090](https://github.com/knowledgepixels/nanodash/commit/3d59090cd45530bad45edc39d26f168c8f084c66))
* setting next snapshot version [skip ci] ([6c1916b](https://github.com/knowledgepixels/nanodash/commit/6c1916b785ef98bad2343ce4fb4f2016f88389bd))

### Refactoring

* replace Utils methods with NanopubUtils defined in the nanopub-java library ([7ce230f](https://github.com/knowledgepixels/nanodash/commit/7ce230f793750d8df2a56d98cec79fe36c68a853))
* replace VocabUtils with the ones defined in the nanopub-java library ([ed9b72e](https://github.com/knowledgepixels/nanodash/commit/ed9b72efaba5911addfd23a80f4274b6fffacb53))

## [4.4.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.3.0...nanodash-4.4.0) (2025-12-15)

### Features

* **NanodashLink:** Don't pass "^" label so it makes good nanopub links ([89837d6](https://github.com/knowledgepixels/nanodash/commit/89837d6a4836ef3659493623daeae17ee460b2c0))
* **ProfiledResource:** Consistently refresh, also for view displays ([a218bb8](https://github.com/knowledgepixels/nanodash/commit/a218bb85c2eaf11aae1199855938fbf47fa08f1f))
* **QueryResultList:** add pagination and navigation for query results ([8f5eb99](https://github.com/knowledgepixels/nanodash/commit/8f5eb99d2020109ddab073757b4ae0e12dcd92cf))

### Dependency updates

* **deps:** update sem-release dependencies to fix security issues ([0ee25fc](https://github.com/knowledgepixels/nanodash/commit/0ee25fcf5c403e9433c5e5d6d1a955d076883a64))

### Bug Fixes

* Increase wait time after failed API request ([f4d9f05](https://github.com/knowledgepixels/nanodash/commit/f4d9f052d184d85a0b33657f93476aee2685d7ef))
* **ItemListPanel:** transient marker caused problems and not needed ([82e7d95](https://github.com/knowledgepixels/nanodash/commit/82e7d952028ca6112d16520520d4b253a0698726))
* **MaintainedResource:** Keep cached results after refresh ([71380b9](https://github.com/knowledgepixels/nanodash/commit/71380b9b0a450711ac5af1b45a8af8743ce9fc3c))
* **QueryResultList:** add output markup for pagination component ([ba8cf37](https://github.com/knowledgepixels/nanodash/commit/ba8cf37c1ee022d987c7ef78ffc8ac86cd4d21b2))

### Build and continuous integration

* **release:** enhance testing workflow to support multiple Java versions ([887a0ff](https://github.com/knowledgepixels/nanodash/commit/887a0ff6afea50329e1808ddb98931cbd39819e2))
* **test:** update to support multiple Java versions and parallel coverage reporting ([1ce543d](https://github.com/knowledgepixels/nanodash/commit/1ce543df6bf6ac29be83847318e7c9bab4924906))

### General maintenance

* add contributing guidelines ([5e74c4d](https://github.com/knowledgepixels/nanodash/commit/5e74c4dcf8380f1c4083e070f8e63c31951991e4))
* **QueryResult:** add abstract base class for displaying query results ([51f8299](https://github.com/knowledgepixels/nanodash/commit/51f8299b133bab3bd82980c0152ef2566d987802))
* **QueryResultDataProvider:** add data provider for query results ([e1e0972](https://github.com/knowledgepixels/nanodash/commit/e1e09721c7aec41cc8c24f31dce6e0f04065e6f1))
* **QueryResultList:** change separator format for improved readability ([cb926fe](https://github.com/knowledgepixels/nanodash/commit/cb926feee08174e1b29f7afd3bddbcd8a3593603))
* **readme:** add badges and contributing section ([587560c](https://github.com/knowledgepixels/nanodash/commit/587560c40ce3a8c39ba1f28a81fcc09e134cbafb))
* setting next snapshot version [skip ci] ([a987b21](https://github.com/knowledgepixels/nanodash/commit/a987b214f227281d9257e80d83962ececa0e15e7))

### Refactoring

* **QueryResult:** simplify QueryResultList and QueryResultTable components ([799fceb](https://github.com/knowledgepixels/nanodash/commit/799fceb2e92892b3e3710c8e29020c2e93e9fe2e))

## [4.3.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.2.0...nanodash-4.3.0) (2025-12-05)

### Features

* **ResourceView:** Move to new model of views and their displays ([ae8e445](https://github.com/knowledgepixels/nanodash/commit/ae8e445c0d3c45cbfbb2d406eb5ecbcb58f0621d))

### Bug Fixes

* **ResourcePartPage:** update breadcrumb navigation to include resource part and full hierarchy ([7fe9042](https://github.com/knowledgepixels/nanodash/commit/7fe9042c23786eb5a52fcb3b96964647230bd883))
* **ViewDisplay:** Correctly consider gen:appliesTo values ([d90b828](https://github.com/knowledgepixels/nanodash/commit/d90b828c8fdd43cefafb905f43c27f03b98217c8))

### General maintenance

* setting next snapshot version [skip ci] ([8949f41](https://github.com/knowledgepixels/nanodash/commit/8949f41a4504ee34d61f438a230c65c452d6ff1d))
* update TODO annotations ([3ae1d94](https://github.com/knowledgepixels/nanodash/commit/3ae1d945d92d01c4d3c8faa1c2586a04df0ede16))

## [4.2.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.1.1...nanodash-4.2.0) (2025-12-04)

### Features

* **ExplorePage:** Recognize target classes of views for redirects ([6c4b6e8](https://github.com/knowledgepixels/nanodash/commit/6c4b6e8afaa7755789c7d93c074a02443396fe44))
* **MaintainedResource:** Use new "appliesTo..." fields ([896c8a2](https://github.com/knowledgepixels/nanodash/commit/896c8a2657076ddc4c437caf11e5fe59482c9217))
* **QueryResultList:** add action button ([9072fc0](https://github.com/knowledgepixels/nanodash/commit/9072fc08361d47599947959073ab50794b7e0be9))
* **ResourceView:** Automatically apply latest version of views ([353a07d](https://github.com/knowledgepixels/nanodash/commit/353a07dd00024d9219e7ecb9ebe861bd22cf8a1c))
* **ResourceView:** Support new appliesToInstancesOf/Namespace preds ([de611cb](https://github.com/knowledgepixels/nanodash/commit/de611cbb69db60308555aeb263e368e9717f96cc))
* **SpacePage:** add breadcrumb navigation ([602c89e](https://github.com/knowledgepixels/nanodash/commit/602c89eb123d6e80913a1e134c101652368e01b7))
* **Space:** Use new "appliesTo..." fields to calculate view displays ([a283441](https://github.com/knowledgepixels/nanodash/commit/a2834411ed6e5bccf9d818c529969fc094c044a5))
* **UserPage:** Add support for view displays ([d38395c](https://github.com/knowledgepixels/nanodash/commit/d38395c02ed903f5c472320123140ab6be63415a))
* **UserPage:** Removing activity panel for now, to give space to views ([0710079](https://github.com/knowledgepixels/nanodash/commit/07100796978c5578a97b7c8d2901626da2dea1d6))
* **UserPage:** Support for view displays (buttons still missing) ([e370fae](https://github.com/knowledgepixels/nanodash/commit/e370fae47c0a4c7bcaff30690078f86753e3e518))
* **ViewDisplay:** Add plain 'appliesTo' predicate support ([c676566](https://github.com/knowledgepixels/nanodash/commit/c676566052f6a03118a32b0d334f8d2612e0f3b7))
* **ViewDisplay:** Allow for deactivating view displays by other admins ([b8bb5f3](https://github.com/knowledgepixels/nanodash/commit/b8bb5f38c84ef79a8134a6503e1cffbc440ecfed))
* **ViewDisplay:** Support appliesToInstancesOf/Namespace overriding ([85d0dba](https://github.com/knowledgepixels/nanodash/commit/85d0dba89d176a4d3e01d67e3462b09450103af1))

### Dependency updates

* **core-deps:** Update dependencies ([40a082f](https://github.com/knowledgepixels/nanodash/commit/40a082f44fa220a435bca6032296f71253accbe1))

### Bug Fixes

* **ExplorePage:** Correct check whether part view applies ([d9c9dcd](https://github.com/knowledgepixels/nanodash/commit/d9c9dcdf7281cc921ce716fd212c1340b2afaf93))
* **ProfiledResource:** Fix showing of views for resource parts ([f47eb09](https://github.com/knowledgepixels/nanodash/commit/f47eb09e8d0ca39c82ffb47c2f659d595f5b7726))
* **ProfiledResource:** Working regular refreshing ([3b0544f](https://github.com/knowledgepixels/nanodash/commit/3b0544f9176ab181fffc31a284adf0455d43397c))
* **QueryResultList:** load action buttons as in tabular view ([820ad1b](https://github.com/knowledgepixels/nanodash/commit/820ad1b80479fce39df25a16b9dcb256fa24d09f))
* **QueryResultList:** populate list with API response data as last step before building to ensure that all the fields are set ([3505aba](https://github.com/knowledgepixels/nanodash/commit/3505aba252e6721d023fc2f6c996f49ba51c9d39))
* **QueryResultList:** remove escape to allow HTML rendering of items in list view ([e489516](https://github.com/knowledgepixels/nanodash/commit/e489516bc9fe6ea3ce59e3b73a36f871c7c73d64))
* update breadcrumb navigation to display the full hierarchy until the root space ([0a08fe3](https://github.com/knowledgepixels/nanodash/commit/0a08fe3be375b7510e182183f56bffb62a3d81ac))
* **Utils:** Array length exception when "?" is found at end of string ([9121001](https://github.com/knowledgepixels/nanodash/commit/9121001256ad51d6a3e70f263b94c6395dcc1dd6))
* **ViewList:** Set namespace parameter when applicable ([3a283a9](https://github.com/knowledgepixels/nanodash/commit/3a283a96b20f9e74db634b4d130b00bd1e24758e))

### Tests

* **SpaceMemberRoleRef:** add unit tests ([7c8ab5d](https://github.com/knowledgepixels/nanodash/commit/7c8ab5d606e0fd2fc96a973064dbed9aca95a644))

### General maintenance

* **QueryResultList:** enhance list item rendering ([2177390](https://github.com/knowledgepixels/nanodash/commit/21773909f7d8e8d03e7dd46635f273918207ace9))
* remove "part of/maintained by" sections in resource and space pages ([73f93db](https://github.com/knowledgepixels/nanodash/commit/73f93dbd38c161d41f348e21ec0fb4b06b5e71b1))
* setting next snapshot version [skip ci] ([d04ca30](https://github.com/knowledgepixels/nanodash/commit/d04ca3027c19dcfa7cc8377cfc6ad69388ed579d))
* Update .gitignore ([63442de](https://github.com/knowledgepixels/nanodash/commit/63442de192952e42be43ffd02d2f6bc535f3a0f3))

### Refactoring

* **ButtonList:** Generalize from Space to ProfiledResource ([0560011](https://github.com/knowledgepixels/nanodash/commit/056001115046e218a62d37a01f6cd9027ccb099d))
* **MaintainedResource:** Move ResourceData to ProfiledResource ([aee48f4](https://github.com/knowledgepixels/nanodash/commit/aee48f47583a872439d8b214cf3493f8e3f66049))
* **QueryResultTable:** remove unused space parameter and update related methods ([ee5c7c1](https://github.com/knowledgepixels/nanodash/commit/ee5c7c1ce6f9f493ed9ac2b9895ae07509be63a7))
* resolve minor issues introduced by conflicts resolution ([e3f9303](https://github.com/knowledgepixels/nanodash/commit/e3f9303659382519477847e6c9b39ed1e675d4ca))
* **Space:** Make subclass of ProfiledResource ([e943d58](https://github.com/knowledgepixels/nanodash/commit/e943d58b5fbf68e3a18947f17e134c0176a2fbc7))
* **Space:** replace Pair with SpaceMemberRoleRef for role management ([f188c2f](https://github.com/knowledgepixels/nanodash/commit/f188c2f798ce4021f047118a0319da77d3cd5cf4))
* **ViewList:** merge code for ResourceParts with the other types ([74f2d8e](https://github.com/knowledgepixels/nanodash/commit/74f2d8e711ce375effe064a96e0d0de13acb4533))

## [4.1.1](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.1.0...nanodash-4.1.1) (2025-11-26)

### Bug Fixes

* **QueryResultTable:** Exception when view is null ([80a4cfb](https://github.com/knowledgepixels/nanodash/commit/80a4cfbd465c0b6ec845a64e6105175cdfa9becd))

### General maintenance

* setting next snapshot version [skip ci] ([2ae3fcf](https://github.com/knowledgepixels/nanodash/commit/2ae3fcf2f4c480e18165ea5ece3bb95ee9e3ec06))
* Update CSS links ([115f8f9](https://github.com/knowledgepixels/nanodash/commit/115f8f9a7247ade175c397c0db959ebf5ffd446f))

## [4.1.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.0.1...nanodash-4.1.0) (2025-11-25)

### Features

* **ResourceView:** Allow for entry-level actions ([e60dff9](https://github.com/knowledgepixels/nanodash/commit/e60dff9b3804bb04baa787b870a25d4ad2402068))
* **ResourceView:** Make explicit ViewResultAction class ([15b9773](https://github.com/knowledgepixels/nanodash/commit/15b9773657d19eec096716e85cf66eb494b6f06e))

### General maintenance

* setting next snapshot version [skip ci] ([b72abfb](https://github.com/knowledgepixels/nanodash/commit/b72abfbfaf91f8ad9ff6e5d02ad5dee1dee762c0))

### Refactoring

* **ResourceView:** Consistent naming ([d400539](https://github.com/knowledgepixels/nanodash/commit/d400539925dd501ed2a960beea2c99773d490a62))

## [4.0.1](https://github.com/knowledgepixels/nanodash/compare/nanodash-4.0.0...nanodash-4.0.1) (2025-11-18)

### Bug Fixes

* **SpaceUserList:** Fix user link ([4e10b17](https://github.com/knowledgepixels/nanodash/commit/4e10b179c8d2045d720f0b2cc27f55ebd89c285a))
* **ViewList:** add support to list view for all the Space subcomponents (e.g. maintained resources) ([61f9e36](https://github.com/knowledgepixels/nanodash/commit/61f9e364edf0baa1d8f54e2fba4542bba809f61f))

### Build and continuous integration

* **deps:** update action actions/setup-java to v5.0.0 ([2a3122e](https://github.com/knowledgepixels/nanodash/commit/2a3122ebd07fc22ef8080cca035a9d8b37dd0c71))

### General maintenance

* add KPXL_TERMS vocabulary class ([16e91ef](https://github.com/knowledgepixels/nanodash/commit/16e91efd4bd3e65ed601a731a14b7896ce24aa83))
* add VocabUtils for namespace and IRI creation ([cac6300](https://github.com/knowledgepixels/nanodash/commit/cac6300672d0b0855fd6cc08f7f80052fc19676f))
* **docker-compose:** add tag to image name and format port mapping ([b57e0fc](https://github.com/knowledgepixels/nanodash/commit/b57e0fc072607fc48cf8b40524bdfe4cb3d378f9))
* setting next snapshot version [skip ci] ([1771b33](https://github.com/knowledgepixels/nanodash/commit/1771b3335a5edc22218ef44d0bdb003092e6c168))

### Refactoring

* replace hardcoded IRIs with KPXL_TERMS constants ([be99b18](https://github.com/knowledgepixels/nanodash/commit/be99b189e18b495084a12d31a9df7c9c50cea20b))

## [4.0.0](https://github.com/knowledgepixels/nanodash/compare/nanodash-3.64.0...nanodash-4.0.0) (2025-11-17)

### ⚠ BREAKING CHANGES

* update version to comply with semantic versioning and force breaking change release

### Features

* "refresh-upon-publish" PublishPage param to force cache refreshing ([73fbd08](https://github.com/knowledgepixels/nanodash/commit/73fbd08e7f880b5b2fcc3169bfc4d012edec0fe8))
* **SpacePage:** Show source links also for roles ([7e3fbcc](https://github.com/knowledgepixels/nanodash/commit/7e3fbcc3c04b9c1d33fa0cc2e280d5f7bffa2625))
* **SpaceUserList:** Show source nanopubs for Space memberships ([82ce154](https://github.com/knowledgepixels/nanodash/commit/82ce1543b3485ff0d91eb177f9e5afbbba4cc0a6))

### Dependency updates

* **deps:** add dependency com.google.cloud.tools:jib-maven-plugin to v3.4.6 ([f8d8834](https://github.com/knowledgepixels/nanodash/commit/f8d8834e0b8730d8b0b9d12e7fe7d314095eead3))
* **deps:** add semantic-release and related packages ([9920e8f](https://github.com/knowledgepixels/nanodash/commit/9920e8fa951b14f005d63d188b164ce19bbb307f))

### Bug Fixes

* Re-trying failed queries 2 times to reduce query failure errors ([70222f9](https://github.com/knowledgepixels/nanodash/commit/70222f9fb383442a7d53f22507fefaa3c6248758))

### Documentation

* **SpaceMemberRole:** add missing javadoc annotations ([1c835e4](https://github.com/knowledgepixels/nanodash/commit/1c835e4737530fdb121b1ee93ff492e201756ce8))

### Build and continuous integration

* **release:** update Docker Hub token env variable name ([4184997](https://github.com/knowledgepixels/nanodash/commit/41849979fdb130438597aa702edc35ce5b1364bb))
* **release:** update release workflow by using semantic-release on "release" branch ([583276d](https://github.com/knowledgepixels/nanodash/commit/583276d7df7697e39a00122e5a21e8c926731e72))

### General maintenance

* **gitignore:** add node_modules ([8f043de](https://github.com/knowledgepixels/nanodash/commit/8f043de311f3c35cdc0d7136c49d881a0c1fef2e))
* **scripts:** remove release.sh since it's now replaced by semantic-release plugin ([bb126e0](https://github.com/knowledgepixels/nanodash/commit/bb126e0fa2bc79e8d9c172e2d7cbf5fa7143599b))
* **scripts:** replace run.sh with run-dev.sh for local development setup ([c067ff5](https://github.com/knowledgepixels/nanodash/commit/c067ff5b74dfbe808b899cb10fb404d06a17dc0d))
* **sem-release:** add release branch configuration ([6fa7eee](https://github.com/knowledgepixels/nanodash/commit/6fa7eeed994202a38f8c9d61e1476b40550faab6))
* **settings:** add Docker registry auth configuration ([97b4fd4](https://github.com/knowledgepixels/nanodash/commit/97b4fd492c2fde833431de4e6ed49a95df72b11b))
* update version to comply with semantic versioning and force breaking change release ([3d7fab1](https://github.com/knowledgepixels/nanodash/commit/3d7fab101001c0220e403dae7ff88c08bfa5aa61))

### Refactoring

* **StatementItem, TemplateContext:** remove generic type parameters for StatementItem class ([7eb8180](https://github.com/knowledgepixels/nanodash/commit/7eb818065b0501f0b5e58aa107479bf472bcc04a))
