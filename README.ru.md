
# reloadable-resource-spring

[![](https://jitpack.io/v/onakrainikoff/reloadable-resource-spring.svg)](https://jitpack.io/#onakrainikoff/reloadable-resource-spring)

`reloadable-resource-spring` это интеграция библиотеки [reloadable-resource-4j](https://github.com/onakrainikoff/reloadable-resource-4j) для Spring.

## Основные возможности
- Управление Spring-бинами, зависящими от данных ресурса.
- Периодическое отслеживание изменений ресурса по времени модификации и перезагрузка управляемых бинов.
- Загрузка данных из файлов, ресурсов classpath, HTTP-эндпоинтов и любых других пользовательских источников данных.
- Распаковка файлов .zip и .gz.
- Преобразование загруженных данных в Java-типы с помощью встроенных или пользовательских мапперов.
- Механизм слушателей для отслеживания событий перезагрузки данных.

Смотрите также документацию [reloadable-resource-4j](https://github.com/onakrainikoff/reloadable-resource-4j/blob/main/README.ru.md).

## Требования

- Java 17 или новее.
- Spring 6.2+ или Spring Boot 3.5+

## Установка

Maven:

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>
```

```xml
<dependency>
    <groupId>com.github.onakrainikoff</groupId>
    <artifactId>reloadable-resource-spring</artifactId>
    <version>1.3.0</version>
</dependency>
<dependency>
    <groupId>com.github.onakrainikoff</groupId>
    <artifactId>reloadable-resource-4j</artifactId>
    <version>1.3.0</version>
</dependency>
```

Gradle:

```groovy
repositories {
    mavenCentral()
    maven { url 'https://jitpack.io' }
}

dependencies {
    implementation 'com.github.onakrainikoff:reloadable-resource-spring:1.3.0'
    implementation 'com.github.onakrainikoff:reloadable-resource-4j:1.3.0'
}
```

## Концепция

Библиотека `reloadable-resource-spring` связывает механизм самоперезагружаемых ресурсов из `reloadable-resource-4j` с жизненным циклом бинов Spring. Вместо ручного опроса ресурсов потребители работают с обычными Spring-бинами, состояние которых автоматически обновляется при изменении внешних данных.

Архитектура интеграции строится на трёх основных элементах:

- Конфигурация (`ReloadableResourceConfiguration`) — декларативно связывает уникальный идентификатор ресурса (`resourceId`), источник данных (`DataLoader`) и расписание проверок.
- Менеджер (`ReloadableResourceManager`) — центральный компонент, который управляет фоновой загрузкой ресурсов и отвечает за пересоздание связанных бинов при поступлении новых данных.
- Декларативные бины (`@ReloadableBean` и `@ReloadableValue`) — обычные Spring-бины, в которые менеджер внедряет актуальные данные при инициализации и при каждом последующем обновлении ресурса.

При обнаружении изменений в источнике менеджер создает новый экземпляр бина, передает в него свежие данные (между этапами `Aware` и `@PostConstruct`), подменяет активный бин и корректно уничтожает устаревший экземпляр. При этом другие бины приложения продолжают работать с актуальной версией через стандартное внедрение зависимостей.


## Использование

1. Ставим аннотации @ReloadableBean и @ReloadableValue в классе бина:

```java
@Service
@ReloadableBean(resourceId = "example")
public class ExampleBean {
    @Autowired
    private ObjectMapper objectMapper;
    private String formatedData;
    
    public String getData() {
        return formatedData;
    }

    @ReloadableValue
    public void setData(JsonNode data) throws JsonProcessingException {
        if (data != null) {
            this.formatedData = objectMapper.writerWithDefaultPrettyPrinter()
                                            .writeValueAsString(data);
        }
    }
}
```

2. Конфигурируем ReloadableResource:

```java
@Configuration
public class SpringConfiguration {
    //...
    @Bean
    public ReloadableResourceConfiguration<JsonNode> reloadableResourceConfiguration(@Autowired DataLoader<JsonNode> dataLoader){
        return ReloadableResourceConfiguration.<JsonNode>builder()
                    .resourceId("example")
                    .dataLoader(dataLoader)
                    .period(60, TimeUnit.SECONDS)
                    .lazyMode(false)
                    .disabled(false)
                    .build();
    }
    //...
}
```

3. Конфигурируем DataLoader:

```java
@Configuration
public class SpringConfiguration {
    //...
    @Bean
    public DataLoader<JsonNode> stubDataLoader(ObjectMapper objectMapper) {
        JsonNode data = objectMapper.valueToTree(Collections.emptyMap());
        return new StubDataLoader<>(data);
    }
    //...
}
```

4. Конфигурируем глобальный ReloadableResourceManager:

```java
@Configuration
public class SpringConfiguration {
    //...  
    @Bean
    public ReloadableResourceManager reloadableManager(@Autowired List<ReloadableResourceConfiguration<?>> configurations) {
        return new ReloadableResourceManager(configurations);
    }
    //...
}
```

5. Внедряем и используем бин с актуальными данными ресурса:

```java
//..
@Autowired
private ExampleBean exampleBean;
//..
public void test() {
    System.out.println(exampleBean.getData());
}
//..
}
```

## Аннотации

1. `@ReloadableBean(resourceId)` помечает Spring-бин для перезагрузки менеджером ReloadableResourceManager при изменении ресурса с идентификатором resourceId.
2. `@ReloadableValue` помечает поле или метод, в которые необходимо установить данные ресурса. Аннотировать можно только одно поле или один метод. Аннотированный метод может принимать от 1 до 3 параметров:

```java
// ... 
    @ReloadableValue
    public void setData(T newData) {
        // обработка только нового значения
    }
// ... 
    @ReloadableValue
    public void setData(T newData, T oldData) {
        // обработка нового и предыдущего значений
        // это может быть удобно для сравнений
    }
// ... 
    @ReloadableValue
    public void setData(T newData, T oldData, MyReloadableBean oldBean) {
        // обработка нового и предыдущего значений
        // и вы можете получить доступ к предыдущему объекту бина — это удобно, если загрузчик данных отправляет только разницу и вам нужно накапливать состояние.
    }
```

Аннотации можно использовать в классах, суперклассах и интерфейсах.

## ReloadableResourceConfiguration

ReloadableResourceConfiguration - это класс описывающий конфигурацию перезагружаемого ресурса:

| Поле | Назначение |
|---|---|
| `resourceId` | уникальный идентификатор, используемый для связывания этого перезагружаемого ресурса с бинами, отмеченными аннотацией @ReloadableBean|
| `dataLoader` | загрузчик, используемый для получения данных ресурса. Подробнее о `DataLoader` и `DataMapper` [см. здесь](https://github.com/onakrainikoff/reloadable-resource-4j/blob/main/README.ru.md#%D0%B8%D1%81%D0%BF%D0%BE%D0%BB%D1%8C%D0%B7%D0%BE%D0%B2%D0%B0%D0%BD%D0%B8%D0%B5) |
| `period` and `periodTimeUnit`| интервал между попытками перезагрузки ресурса|
| `lazyMode` | если true (по умолчанию false) — связанные бины будут созданы со значением null, а первая загрузка данных ресурса выполнится асинхронно уже после инициализации бина|
| `disabled` | если true (по умолчанию false) — этот ресурс не создается и не перезагружается менеджером. Связанные бины будут созданы, но процесс установки значения никогда не будет вызван|
| `listeners` | слушатели, которые уведомляются о результатах перезагрузки только этого ресурса|


## DataLoader
DataLoader загружает данные ресурса, при необходимости используя время предыдущей модификации источника, чтобы избежать повторной загрузки неизменённых данных. Подробнее о DataLoader и DataMapper [см. здесь](https://github.com/onakrainikoff/reloadable-resource-4j/blob/main/README.ru.md#%D0%B8%D1%81%D0%BF%D0%BE%D0%BB%D1%8C%D0%B7%D0%BE%D0%B2%D0%B0%D0%BD%D0%B8%D0%B5).

Для перезагружаемого ресурса можно определить несколько загрузчиков DataLoader следующим образом:

```java
    @Bean
    @ConditionalOnProperty(name = "reloadable.example.dataLoader.type", havingValue = "http")
    public DataLoader<JsonNode> httpDataLoader(
            @Value("${reloadable.example.dataLoader.url}") String url
    ){
        return new HttpDataLoader<>(url, new JsonNodeDataMapper());
    }

    @Bean
    @ConditionalOnProperty(name = "reloadable.example.dataLoader.type", havingValue = "file")
    public DataLoader<JsonNode> fileDataLoader(
            @Value("${reloadable.example.dataLoader.path}") String path
    ){
        return new FileDataLoader<>(path, new JsonNodeDataMapper());
    }

    @Bean
    @ConditionalOnProperty(name = "reloadable.example.dataLoader.type", havingValue = "stub")
    public DataLoader<JsonNode> stubDataLoader(ObjectMapper objectMapper) {
        JsonNode data = objectMapper.valueToTree(Collections.emptyMap());
        return new StubDataLoader<>(data);
    }

```

## ReloadableResourceManager

ReloadableResourceManager интегрирует перезагружаемые ресурсы в жизненный цикл Spring-бинов.
С одной стороны, менеджер создает перезагружаемые ресурсы и асинхронно предзагружает их данные.
С другой стороны, он управляет жизненным циклом бинов, отмеченных аннотацией @ReloadableBean.

### Конфигурация

ReloadableResourceManager объявляется только один раз для всех перезагружаемых ресурсов приложения.

Через ReloadableResourceManager можно добавить пользовательские слушатели ReloadableListener сразу для всех ресурсов.

Через ReloadableResourceManager можно задать пользовательский ScheduledExecutorService для всех ресурсов.

Через ReloadableResourceManager можно задать пользовательский логгер ReloadableLogger.

### Жизненный цикл

При изменении ресурса менеджер создает новый экземпляр аннотированного бина с новым значением данных ресурса и уничтожает предыдущий экземпляр.
Установка значения выполняется в поле или метод, отмеченные аннотацией @ReloadableValue, и происходит между этапами `Aware` и @PostConstruct.

### LazyMode

Для конфигурации ReloadableResourceConfiguration с параметром `lazyMode=true` связанные бины будут созданы со значением value=null, а первая загрузка данных ресурса выполнится асинхронно уже после инициализации бина.

### Disabled

Для конфигурации ReloadableResourceConfiguration с параметром `disabled=true ` менеджер не будет создавать перезагружаемый ресурс. Связанные бины будут созданы, но процесс установки значения никогда не будет вызван.

## Зависимости

| Зависимость | Версия |
|---|---:|
| `org.apache.commons:commons-lang3` | `3.18.0` |
| `commons-io:commons-io` | `2.16.1` |
| `org.apache.httpcomponents.client5:httpclient5` | `5.6.5` |
| `com.fasterxml.jackson.core:jackson-databind` | `2.22.4` |

## Лицензия

Этот проект распространяется под лицензией Apache License 2.0. Подробнее см. в файле [LICENSE](LICENSE).
