"# site-validator" 
# Site validator: A custom crawler to validate tags

**Technical Documentation**
**Site Validator: A custom crawler to validate tags.**

Prepared by: Yasir Qureshi.
Dated: December 20, 2019.

1.Introduction.

Site validator was initially created as a quick solution to produce an export for North Highland team. It evolved from a standalone java program to a REST service that can be deployed on any Java/Jakarta Enterprise Edition compliant application server.

2.Technical requirements

1. Consume list of input site URL&#39;s and validate if One Trust Tag is present on site
2. Consume list of input site URL&#39;s and validate if Google Tag Manager Tag is present on site.
3. Consume list of input URL&#39;s and produce export with results.
4. Export can be in JSON format.
5. Export can be in delimited format with ability to choose delimiter. For example, a csv or &#39;|&#39; delimited.
6. Ability to define timeout for a site crawl in seconds.
7. Use multithreading to crawl multiple site at a time for better response time.
8. Ability to run site validator as a standalone program.
9. Ability to invoke site validator as an API endpoint (REST URL)

3.Technology stack

Site validator is built using:

- Java Standard Edition (version 11.0)
- Jakarta Enterprise Edition (version 9)
- JSoup API
- Jackson API
- Log4J
- Gradle build tool
- Wildfly application server (version 18)
- Eclipse IDE for Enterprise Java Developers (version: 2019-09 R (4.13.0)
- Postman ( v7.14.0 )

4.User guide

Site validator can be used in two different ways:

4.1 Standalone mode (Jar file)
In stand alone mode site validator can be invoked as a command using terminals like command prompt, Power Shell, etc.

java -jar sitevalidator.jar  \&lt;\* input file path\&gt;   \&lt;\* output file path\&gt;  \&lt;\* response format\&gt;   \&lt;delimiter (required when response format is delimited\&gt;  \&lt;site crawl timeout in seconds\&gt;

Note: All &#39;\*&#39; marked parameters are required, remaining are optional.

where
**\&lt;\*input file path\&gt; (required)**: is path of file with URL&#39;s to crawl. Each URL should be on a new line with no spaces and blank line. For example:

https://www.coca-cola.al/al/home/

https://www.coca-cola.al/fanta/al/home/

https://www.coca-cola.al/sprite/al/home/

https://coke.at/kinley/de/home/

[https://www.coke.at/adez/de/home](https://www.coke.at/adez/de/home)

**\&lt;\* output file path\&gt; (required)**: is path of export file with crawl results.

**\&lt;\* response format\&gt; (required):** Format of export file. Valid values are: &#39;json&#39; and &#39;delimited&#39; (case insensitive)   **   **

**\&lt;\* delimiter\&gt; (optional):** Required when response format is delimited. Example: &#39;,&#39; (csv), &#39;|&#39;, &#39;:&#39;, &#39;;&#39; etc.

**\&lt;\* site crawl timeout in seconds \&gt; (optional):** Timeout to crawl an individual URL provided in input file. If not provided default is 8 seconds.

**Example commands**

java -jar sitevalidator.jar c:\sitevalidator\siteurls.txt c:\sitevalidator\export.pipe delimited &#39;|&#39;
java -jar sitevalidator.jar c:\sitevalidator\siteurls.txt c:\sitevalidator\export.csv delimited &#39;,&#39;
java -jar sitevalidator.jar c:\sitevalidator\siteurls.txt c:\sitevalidator\export.json json
java -jar sitevalidator.jar c:\sitevalidator\siteurls.txt c:\sitevalidator\export.csv delimited &#39;,&#39; 6
java -jar sitevalidator.jar c:\sitevalidator\siteurls.txt c:\sitevalidator\export.json json 6

4.2 REST / Web mode

When site validator is deployed on Jakarta Enterprise Edition (JEE) complainant application  server as an REST application, it exposes an endpoint that can be invokes by enternal programs like: UI, Curl, or tools like Postman. Site validator supports @GET and @POST Http verbs. Postman collection is located under code repo and can be reused, collection is located under: sitevalidator\postman\ sitevalidator.postman\_collection.json

**@GET request**
http://localhost:8080/sitevalidator/api/validatetag?urls=https://coca-cola.by,http://www.fuzetea.bg
GET request support list of site URL's as comma separated values. GET request only supports JSON format.

**@POST request**
POST request provides export format: JSON, CSV, XML, and any other delimited format for example &#39;I&#39;. POST works by taking list of input files and produce a file with specified format.

Example POST requests:
1. JSON file export
[http://localhost:8080/sitevalidator/api/validatetag/file](http://localhost:8080/sitevalidator/api/validatetag/file)

2. CSV delimited export
[http://localhost:8080/sitevalidator/api/validatetag/file](http://localhost:8080/sitevalidator/api/validatetag/file)

3.         Pipe '|' delimited export
[http://localhost:8080/sitevalidator/api/validatetag/file](http://localhost:8080/sitevalidator/api/validatetag/file)

