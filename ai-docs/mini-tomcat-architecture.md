# Mini Tomcat 启动与运行架构流程图

本文档基于当前 `min-tomcat` 项目源码绘制，重点展示启动组装、生命周期传播、请求处理、容器映射、GET/POST 解析与响应写回。

## 1. 整体组件架构

```mermaid
flowchart TD
    Bootstrap["Bootstrap<br/>程序入口"] --> MiniTomcat["MiniTomcat<br/>门面类，组装服务器"]

    MiniTomcat --> Server["StandardServer<br/>整个服务器进程"]
    MiniTomcat --> Context["StandardContext(ROOT)<br/>Web 应用上下文"]

    Context --> HelloWrapper["StandardWrapper<br/>mapping: /<br/>servlet: HelloServlet"]
    Context --> EchoWrapper["StandardWrapper<br/>mapping: /echo<br/>servlet: EchoServlet"]

    MiniTomcat --> Host["StandardHost(localhost)<br/>虚拟主机"]
    Host --> Context

    MiniTomcat --> Engine["StandardEngine(min-tomcat)<br/>容器树入口"]
    Engine --> Host

    MiniTomcat --> Connector["HttpConnector<br/>HTTP 网络入口"]
    MiniTomcat --> Service["StandardService(Catalina)<br/>连接 Connector 和 Engine"]

    Service --> Engine
    Service --> Connector

    Service --> Mapper["Mapper<br/>请求路径映射器"]
    Mapper --> Engine
    Connector --> Mapper

    Server --> Service
```

## 2. 启动组装流程

```mermaid
sequenceDiagram
    participant Main as Bootstrap.main()
    participant Tomcat as MiniTomcat
    participant Server as StandardServer
    participant Context as StandardContext
    participant Host as StandardHost
    participant Engine as StandardEngine
    participant Connector as HttpConnector
    participant Service as StandardService
    participant Mapper as Mapper

    Main->>Main: resolvePort(args)
    Main->>Tomcat: new MiniTomcat(port)

    Tomcat->>Server: new StandardServer()
    Tomcat->>Context: new StandardContext("ROOT")
    Tomcat->>Host: new StandardHost("localhost", context)
    Tomcat->>Engine: new StandardEngine("min-tomcat", host)
    Tomcat->>Connector: new HttpConnector(port)
    Tomcat->>Service: new StandardService("Catalina", engine, connector)
    Service->>Mapper: new Mapper(engine)
    Service->>Connector: connector.setMapper(mapper)
    Tomcat->>Server: server.addService(service)
```

## 3. Servlet 注册流程

```mermaid
sequenceDiagram
    participant Main as Bootstrap.main()
    participant Tomcat as MiniTomcat
    participant Context as StandardContext
    participant Hello as HelloServlet
    participant Echo as EchoServlet
    participant HelloWrapper as StandardWrapper("/")
    participant EchoWrapper as StandardWrapper("/echo")

    Main->>Tomcat: addServlet("/", "helloServlet", new HelloServlet())
    Tomcat->>Context: addServlet("/", "helloServlet", helloServlet)
    Context->>Context: normalizePath("/")
    Context->>HelloWrapper: new StandardWrapper("helloServlet", "/", helloServlet)
    Context->>Context: wrappers.put("/", helloWrapper)

    Main->>Tomcat: addServlet("/echo", "echoServlet", new EchoServlet())
    Tomcat->>Context: addServlet("/echo", "echoServlet", echoServlet)
    Context->>Context: normalizePath("/echo")
    Context->>EchoWrapper: new StandardWrapper("echoServlet", "/echo", echoServlet)
    Context->>Context: wrappers.put("/echo", echoWrapper)
```

## 4. 生命周期启动传播

```mermaid
sequenceDiagram
    participant Main as Bootstrap.main()
    participant Tomcat as MiniTomcat
    participant Server as StandardServer
    participant Service as StandardService
    participant Engine as StandardEngine
    participant Host as StandardHost
    participant Context as StandardContext
    participant ContextListener as ContextListener
    participant Wrapper as StandardWrapper
    participant Servlet as Servlet
    participant Connector as HttpConnector

    Main->>Tomcat: start()
    Tomcat->>Server: start()
    Server->>Server: LifecycleBase.start()
    Server->>Service: start()

    Service->>Service: LifecycleBase.start()
    Service->>Engine: start()

    Engine->>Engine: LifecycleBase.start()
    Engine->>Host: start()

    Host->>Host: LifecycleBase.start()
    Host->>Context: start()

    Context->>Context: LifecycleBase.start()
    Context->>ContextListener: contextInitialized(event)
    Context->>Wrapper: start()

    Wrapper->>Wrapper: LifecycleBase.start()
    Wrapper->>Servlet: init()

    Service->>Connector: start()
    Connector->>Connector: LifecycleBase.start()
    Connector->>Connector: new ServerSocket()
    Connector->>Connector: serverSocket.setReuseAddress(true)
    Connector->>Connector: serverSocket.bind(port)
    Connector->>Connector: Executors.newFixedThreadPool(workerCount)
    Connector->>Connector: new Thread(this, "min-tomcat-acceptor")
    Connector->>Connector: acceptorThread.start()

    Main->>Tomcat: await()
    Tomcat->>Server: await()
    Server->>Server: CountDownLatch.await()
```

## 5. 运行时线程模型

```mermaid
flowchart TD
    MainThread["main 线程<br/>Bootstrap.main"] --> Await["StandardServer.await()<br/>阻塞等待关闭"]

    AcceptorThread["min-tomcat-acceptor 线程<br/>HttpConnector.run"] --> Accept["serverSocket.accept()<br/>等待客户端连接"]
    Accept --> Socket["Socket<br/>一个客户端连接"]
    Socket --> Submit["workers.execute(HttpProcessor)"]

    WorkerPool["固定大小工作线程池<br/>Executors.newFixedThreadPool"] --> Worker1["worker thread 1<br/>处理请求"]
    WorkerPool --> Worker2["worker thread 2<br/>处理请求"]
    WorkerPool --> WorkerN["worker thread N<br/>处理请求"]

    Submit --> WorkerPool
    Worker1 --> Processor["HttpProcessor.run()"]
    Worker2 --> Processor
    WorkerN --> Processor
```

## 6. 一次请求的完整处理流程

```mermaid
sequenceDiagram
    participant Client as Browser/curl
    participant Connector as HttpConnector
    participant WorkerPool as Worker Thread Pool
    participant Processor as HttpProcessor
    participant Parser as HttpRequestParser
    participant Request as HttpRequest
    participant Mapper as Mapper
    participant Engine as StandardEngine
    participant Host as StandardHost
    participant Context as StandardContext
    participant RequestListener as RequestListener
    participant Wrapper as StandardWrapper
    participant FilterChain as ApplicationFilterChain
    participant Filter as Filter
    participant Servlet as HttpServlet
    participant Response as HttpResponse

    Client->>Connector: TCP connect + HTTP request
    Connector->>Connector: serverSocket.accept()
    Connector->>Connector: socket.setSoTimeout(10000)
    Connector->>WorkerPool: execute(new HttpProcessor(socket, mapper))

    WorkerPool->>Processor: run()
    Processor->>Processor: getInputStream()
    Processor->>Processor: getOutputStream()
    Processor->>Parser: parse(input)

    Parser->>Parser: readLine(input)
    Parser->>Parser: split request line
    Parser->>Parser: validate method GET/POST
    Parser->>Parser: readHeaders(input)
    Parser->>Parser: parseContentLength(...)
    Parser->>Parser: readBody(input, contentLength)
    Parser->>Parser: split path and queryString
    Parser->>Parser: decode(path)
    Parser->>Request: new HttpRequest(...)
    Parser->>Request: addParameter(...) from query
    Parser->>Request: addParameter(...) from POST form
    Parser-->>Processor: request

    Processor->>Response: new HttpResponse()
    Processor->>Mapper: map(request.getPath())
    Mapper->>Engine: findWrapper(path)
    Engine->>Host: findWrapper(path)
    Host->>Context: findWrapper(path)
    Context->>Context: normalizePath(path)
    Context-->>Host: wrapper or null
    Host-->>Engine: wrapper or null
    Engine-->>Mapper: wrapper or null
    Mapper-->>Processor: wrapper or null

    alt wrapper exists
        Processor->>Wrapper: service(request, response)
        Wrapper->>Context: fireRequestInitialized(request)
        Context->>RequestListener: requestInitialized(event)
        Wrapper->>FilterChain: new ApplicationFilterChain(filters, servlet)
        Wrapper->>FilterChain: doFilter(request, response)
        FilterChain->>Filter: doFilter(request, response, chain)
        Filter->>FilterChain: chain.doFilter(request, response)
        FilterChain->>Servlet: service(request, response)
        Servlet->>Servlet: doGet(...) or doPost(...)
        Servlet->>Response: setContentType(...)
        Servlet->>Response: write(...)
        Wrapper->>Context: fireRequestDestroyed(request)
        Context->>RequestListener: requestDestroyed(event)
    else wrapper not found
        Processor->>Response: sendError(404, ...)
    end

    Processor->>Response: commit(output)
    Response->>Client: status line
    Response->>Client: headers
    Response->>Client: blank line
    Response->>Client: body
    Processor->>Processor: close socket
```

## 7. HTTP 请求解析细节

```mermaid
flowchart TD
    Input["Socket InputStream"] --> ReadRequestLine["readLine(input)<br/>读取请求行"]

    ReadRequestLine --> BlankCheck{"请求行为空？"}
    BlankCheck -- "是" --> ReturnNull["return null<br/>空连接不响应"]
    BlankCheck -- "否" --> SplitRequestLine["requestLine.split(' ', 3)"]

    SplitRequestLine --> ValidParts{"是否有 method、target、protocol 三段？"}
    ValidParts -- "否" --> BadRequest1["throw BadRequestException<br/>Invalid request line"]
    ValidParts -- "是" --> ParseMethod["method = upperCase(parts[0])"]

    ParseMethod --> MethodCheck{"method 是 GET 或 POST？"}
    MethodCheck -- "否" --> BadRequest2["throw BadRequestException<br/>Only GET and POST are supported"]
    MethodCheck -- "是" --> ReadHeaders["readHeaders(input)<br/>读到空行为止"]

    ReadHeaders --> ContentLength["parseContentLength(headers['content-length'])"]
    ContentLength --> ReadBody["readBody(input, contentLength)"]

    ReadBody --> SplitTarget["拆分 requestTarget<br/>path + queryString"]
    SplitTarget --> DecodePath["decode(path)"]
    DecodePath --> CreateRequest["new HttpRequest(...)"]

    CreateRequest --> ParseQuery["readParameters(queryString, request)"]
    ParseQuery --> IsPostForm{"POST 且 Content-Type 是<br/>application/x-www-form-urlencoded？"}
    IsPostForm -- "是" --> ParseForm["readParameters(bodyText, request)"]
    IsPostForm -- "否" --> Done["return request"]
    ParseForm --> Done
```

## 8. GET /echo 请求流

```mermaid
flowchart TD
    Client["curl 'http://localhost:8080/echo?name=codex'"] --> Accept["HttpConnector.accept()"]
    Accept --> Processor["HttpProcessor.run()"]
    Processor --> Parser["HttpRequestParser.parse()"]

    Parser --> Method["method = GET"]
    Parser --> Path["path = /echo"]
    Parser --> Query["queryString = name=codex"]
    Query --> Params["parameters<br/>name -> [codex]"]

    Processor --> Map["Mapper.map('/echo')"]
    Map --> Engine["StandardEngine.findWrapper('/echo')"]
    Engine --> Host["StandardHost.findWrapper('/echo')"]
    Host --> Context["StandardContext.findWrapper('/echo')"]
    Context --> Wrapper["StandardWrapper<br/>EchoServlet"]

    Wrapper --> Service["EchoServlet.service()"]
    Service --> Dispatch["HttpServlet.service()<br/>dispatch by method"]
    Dispatch --> DoGet["EchoServlet.doGet()"]
    DoGet --> Render["render(request, response)"]
    Render --> Write["response.write(...)"]
    Write --> Commit["response.commit(output)"]
    Commit --> Result["HTTP/1.1 200 OK<br/>method/path/query/parameters/body"]
```

## 9. POST /echo 请求流

```mermaid
flowchart TD
    Client["curl -X POST '/echo' -d 'name=codex&lang=java'"] --> Accept["HttpConnector.accept()"]
    Accept --> Processor["HttpProcessor.run()"]
    Processor --> Parser["HttpRequestParser.parse()"]

    Parser --> Method["method = POST"]
    Parser --> Path["path = /echo"]
    Parser --> Headers["headers<br/>content-type<br/>content-length"]
    Headers --> BodyLength["parseContentLength(...)"]
    BodyLength --> Body["readBody(...)<br/>name=codex&lang=java"]
    Body --> FormCheck{"application/x-www-form-urlencoded？"}
    FormCheck -- "是" --> Params["parameters<br/>name -> [codex]<br/>lang -> [java]"]

    Processor --> Map["Mapper.map('/echo')"]
    Map --> Context["Engine -> Host -> Context"]
    Context --> Wrapper["StandardWrapper<br/>EchoServlet"]
    Wrapper --> Service["EchoServlet.service()"]
    Service --> Dispatch["HttpServlet.service()<br/>dispatch by method"]
    Dispatch --> DoPost["EchoServlet.doPost()"]
    DoPost --> Render["render(request, response)"]
    Render --> Commit["response.commit(output)"]
    Commit --> Result["HTTP/1.1 200 OK<br/>回显 POST 解析结果"]
```

## 10. 响应写回流程

```mermaid
flowchart TD
    Servlet["Servlet 业务代码"] --> SetHeader["response.setContentType(...)<br/>或 setHeader(...)"]
    Servlet --> WriteBody["response.write(text)<br/>写入 ByteArrayOutputStream"]

    SetHeader --> Commit["response.commit(output)"]
    WriteBody --> Commit

    Commit --> Check["ensureNotCommitted()"]
    Check --> Date["补默认 Header<br/>Date / Server / Content-Type"]
    Date --> Length["计算 Content-Length = body.size()"]
    Length --> Connection["Connection: close"]

    Connection --> StatusLine["写响应行<br/>HTTP/1.1 200 OK"]
    StatusLine --> Headers["逐行写 Header"]
    Headers --> BlankLine["写空行"]
    BlankLine --> Body["写 Body 字节"]
    Body --> Flush["output.flush()"]
    Flush --> Mark["committed = true"]
```

## 11. 404 错误流程

```mermaid
flowchart TD
    Request["请求路径<br/>例如 /not-found"] --> Mapper["Mapper.map(path)"]
    Mapper --> Engine["StandardEngine.findWrapper(path)"]
    Engine --> Host["StandardHost.findWrapper(path)"]
    Host --> Context["StandardContext.findWrapper(path)"]
    Context --> Missing{"找到 Wrapper？"}

    Missing -- "否" --> Send404["response.sendError(404, ...)"]
    Send404 --> Clear["headers.clear()<br/>body.reset()"]
    Clear --> ErrorBody["写入错误文本"]
    ErrorBody --> Commit["response.commit(output)"]
    Commit --> Client["HTTP/1.1 404 Not Found"]

    Missing -- "是" --> Wrapper["wrapper.service(...)"]
```

## 12. 停止流程

```mermaid
sequenceDiagram
    participant Shutdown as ShutdownHook / Stop
    participant Tomcat as MiniTomcat
    participant Server as StandardServer
    participant Service as StandardService
    participant Connector as HttpConnector
    participant Engine as StandardEngine
    participant Host as StandardHost
    participant Context as StandardContext
    participant Wrapper as StandardWrapper
    participant Servlet as Servlet

    Shutdown->>Tomcat: stopQuietly()
    Tomcat->>Server: stop()
    Server->>Service: stop()

    Service->>Connector: stop()
    Connector->>Connector: serverSocket.close()
    Connector->>Connector: workers.shutdown()
    Connector->>Connector: awaitTermination(...)
    Connector->>Connector: shutdownNow() if timeout

    Service->>Engine: stop()
    Engine->>Host: stop()
    Host->>Context: stop()
    Context->>Wrapper: stop()
    Wrapper->>Servlet: destroy()

    Server->>Server: awaitLatch.countDown()
```
