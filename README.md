# OpenDMA Search Parser for Java

Parser for [OpenDMA Full-Text Search Expression](https://github.com/OpenDMA/opendma-spec/blob/main/OpenDMA-Spec.md#section-iii1-opendma-full-text-search-expression) and [OpenDMA Object Search Expression](https://github.com/OpenDMA/opendma-spec/blob/main/OpenDMA-Spec.md#section-iii2-opendma-object-search-expression).

## Usage

This project is available on Maven Central. Add the following dependency to your Maven project:
```
    <dependencies>
        <dependency>
            <groupId>org.opendma</groupId>
            <artifactId>opendma-search-parser</artifactId>
            <version>0.9</version>
        </dependency>
    </dependencies>
```

Parse OSE and FTSE expressions into internal representations:

```java
import org.opendma.parser.ose.OseQuery;
import org.opendma.parser.ose.OseParser;
import org.opendma.parser.ftse.FtseExpression;
import org.opendma.parser.ftse.FtseParser;

try {
    OseQuery query = OseParser.parse(input);
    // ... work with query
} catch (OseParseException expected) {
    // Handle parse errors
}

try {
    FtseExpression expr = FtseParser.parse(input);
    // ... work with expr
} catch (FtseParseException expected) {
    // Handle parse errors
}
```

## Building and Contributing

Check out the code and build it with maven as usual (e.g. `mvn clean package`).
