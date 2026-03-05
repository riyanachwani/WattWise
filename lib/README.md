# Libraries

The JAR files are not stored in git. Run `scripts/fetch-libs.sh` once to download them here from Maven Central:

- `mysql-connector-j-8.0.33.jar`: MySQL JDBC driver used by the app
- `AbsoluteLayout-RELEASE210.jar`: layout used by the NetBeans forms (NetBeans already ships it)
- `junit-4.13.2.jar` and `hamcrest-core-1.3.jar`: unit tests
- `h2-2.2.224.jar`: in-memory database used by the data access tests
