# 05.2 JDBC. Entity Persistence

[Оригинал PPTX](<../../АКС 2026/модули/05.2 JDBC. Entity Persistence.pptx>)

## Слайд 1 — Java Database Connectivity

Занятие  5.2.1

## Слайд 2 — План занятия

1

Структура  JDBC

Виды драйверов

Основные интерфейсы

Виды подключений

Выполнение  SQL- операторов

Взаимодействие с СУБД

## Слайд 3 — JDBC

Java Database Connectivity  –  стандарт взаимодействия между базами данных и  Java- приложениями

API  для доступа к  SQL- совместимым базам данных

Интерфейсная модель, обеспечивающая взаимодействие с базой данных

	   https://www.oracle.com/java/technologies/javase/javase-tech-database.html

2

## Слайд 4 — Состав  JDBC

JDBC API Содержит набор классов и интерфейсов, определяющий  Java- ориентированный доступ к базам данных. Объявлены в пакетах  java.sql   и  javax.sql

JDBC-driver Специфический для каждой базы данных драйвер, с помощью которого  JDBC  превращает вызовы уровня  API  в «родные» команды сервера баз данных. Бывают 4-х типов

3

## Слайд 5 — Тип драйвера 1 JDBC-ODBC Bridge

Отображают вызовы  JDBC-API  в вызовы другого  API ( не источника данных)

Классический пример – отображение в вызовы  ODBC- драйвера

Проблемы переносимости и эффективности

4

## Слайд 6 — Тип драйвера 2 Native API Partly Java Technology-enabled

Используется специфический  для конкретного источника данных специализированный  API

В большинстве случаев создается в виде  native- библиотек

Проблемы те же

5

## Слайд 7 — Тип драйвера 3 Pure Java Driver for Database Middleware

Полностью написан на  Java

Обеспечивает обращение клиента к клиентской части сервера БД

На клиентской машине должно быть запущено  промежуточное ПО, которое получает запросы клиента и передает их серверу БД

6

## Слайд 8 — Тип драйвера 4 Direct-to-Database Pure Java

Полностью написан на  Java

Драйвер сам, без дополнительного промежуточного сервера, способен общаться по сети с сервером БД

Иногда такие драйвера называют «тонкими» ( thin)

7

## Слайд 9 — Основные интерфейсы

javax.sql.DataSource Загрузка и запуск  JDBC- драйвера, получение соединения с БД

java.sql.Connection Формирование запросов к источнику данных и управление транзакциями

java.sql.Statement   java.sql.PreparedStatement   java.sql.CollableStatement Позволяют отправить запрос к источнику данных

8

## Слайд 10 — Основные интерфейсы

java.sql.ResultSet Позволяет перемещаться по набору данных, возвращаемых оператором  SELECT , и считывать значения отдельных полей в текущей записи

java.sql.ResultSetMetaData Позволяет получить информацию о структуре набора данных: количество полей, их названия, тип и т.д.

java.sql.DatabaseMetaData Позволяет получить информацию о структуре самого источника данных

9

## Слайд 11 — Загрузка драйвера ( DriverManager )

Указание в свойстве java – Djdbc.drivers = interbase.interclient.Driver

Явная регистрация DriverManager.registerDriver (Driver  driver )

Явная загрузка Class . forName ( "oracle . jdbc . driver . OracleDriver " )

10

## Слайд 12 — Подключение ( DriverManager )

Используется методы  DriverManager

	public static Connection  getConnection (   String  url )throws  SQLException

public static Connection  getConnection (   String  url , String user, String password)   throws  SQLException

	 public static Connection  getConnection (   String  url , Properties info)   throws  SQLException

11

## Слайд 13 — URL  соединения

Задается в формате: jdbc : субпротокол:дополнительное_имя

JDBC Ключевое слово, представляющее тип драйвера базы

Субпротокол Определяет тип базы, с которой должно устанавливаться соединение

Дополнительное_имя Дополнительная информация, необходимая для установки соединения  с конкретным типом базы данных

	 jdbc:oracle:thin :@SERVER:PORT:DBNAME

  	 jdbc:oracle:thin :@ServerName:1521:TSP

12

## Слайд 14 — Пример ( DriverManager )

13

import java.sql.\*;

class  TestThinApp  {

  public static void main (String  args \[\])

    throws  ClassNotFoundException ,  SQLException  {

     Class.forName (" oracle.jdbc.driver.OracleDriver ");

    Connection  conn  =  DriverManager.getConnection (       " jdbc:oracle:thin :@dssnt01:1521:dssora01",

      " scott","tiger ");

    // ...

     conn.close ( );

  }

}

## Слайд 15 — Подключение ( DataSource . Версия 1)

14

import java.sql.\*;

import  oracle.jdbc.pool .\*;

class  TestThinDSApp  {

   public static void main (String  args \[\])      throws  ClassNotFoundException ,  SQLException  {

     OracleDataSource   ds  = new  OracleDataSource  ( );

     ds.setDriverType ("thin");

     ds.setServerName ("dssw2k01");

     ds.setPortNumber (1521);

     ds.setDatabaseName (" orcl ");

     ds.setUser (" scott ");

     ds.setPassword ("tiger");

     Connection  conn  =  ds.getConnection ( );

     //...

     conn.close ( );

  }

}

## Слайд 16 — Регистрация подключения

15

import java.sql.\*;

import  java.util .\*;

import  javax.naming .\*;

import  oracle.jdbc.pool .\*;

public class  TestDSBind  {

   public static void main (String  args  \[\])       throws  SQLException ,  NamingException  {

     Context  ctx  = null;

    Properties prop = new Properties( );

     prop.setProperty ( Context.INITIAL_CONTEXT_FACTORY ,

       " com.sun.jndi.fscontext.RefFSContextFactory ");

     prop.setProperty ( Context.PROVIDER_URL ,   "file:/JNDI/JDBC");

     ctx  = new  InitialContext (prop);

     OracleDataSource   ds  = new  OracleDataSource ();

    //... Настройка источника данных

     ctx.bind (" joe ",  ds ) ;

   }

}

## Слайд 17 — Использование подключения

16

import java.sql.\*;

import javax.sql.\*;

import  javax.naming .\*;

import  java.util .\*;

public class  TestDSLookUp  {

   public static void main (String\[\] a)       throws  SQLException ,  NamingException  {

     Context  ctx  = null;

    Properties prop = new Properties( );

     prop.setProperty ( Context.INITIAL_CONTEXT_FACTORY ,

       " com.sun.jndi.fscontext.RefFSContextFactory ");

     prop.setProperty ( Context.PROVIDER_URL ,   "file:/JNDI/JDBC");

     ctx  = new  InitialContext (prop);

     DataSource   ds  = ( DataSource ) ctx.lookup (" joe ");

     Connection  conn  =  ds.getConnection ( );

    // ...

     conn.close ( );

   }

}

## Слайд 18 — Возникает вопрос…

И зачем все это надо?..

А вот за этим:

Настройка и использование могут происходить в  различных  местах

При использовании необходимо знать  только имя объекта

Чаще всего настройка и связывание с именем производятся средствами  сервера приложений

17

## Слайд 19 — Подключение ( DataSource . Версия 2)

18

InitialContext   ic  =

   new   InitialContext ( );

DataSource   ds  =  ic.lookup (   " java:comp / env / jdbc / myDB ");

Connection  conn  =  ds.getConnection ( );

//...

conn.close ( );

## Слайд 20 — java.sql.Connection

Это интерфейс

Реализующие его объекты представляют собой установленное соединение

Содержит методы:

Порождения объектов запросов и команд

Порождения объектов специфических типов

Управления транзакциями

Закрытия соединения

19

## Слайд 21 — java.sql.Statement

Интерфейс предназначен для формирования  SQL- команд, которые не содержат параметров, и для получения результата их выполнения

Экземпляр может быть получен с помощью методов интерфейса  Connection : Statement  createStatement ()

20

## Слайд 22 — Виды  SQL- операторов

« SELECT- операторы» Возвращают набор данных как множество записей (возможно, пустое)

« UPDATE- операторы» Возвращают либо признак завершения, либо один или несколько вспомогательных параметров

21

## Слайд 23 — Примеры выполнения операторов

22

Statement  statS  =

           connection.createStatement ();

ResultSet   rs  =  statS.executeQuery (

               "SELECT \* FROM  my_table ");

Statement  statU  =

           connection.createStatement ();

int   numberOfDeletedRecords  =

           statU.executeUpdate (

               "DELETE FROM  my_table ");

## Слайд 24 — Примеры выполнения операторов

23

String  sql  = "...";

Statement stat =  connection.createStatement ();

boolean  b =  stat.execute ( sql );

if (b == true) {        // Выполнен  SELECT- оператор

   ResultSet   rs  =  stat.getResultSet ();

   int  id;

  while( rs.next ())

  {

    id =  rs.getInt (1);

    ...

  }

}

else {                  // Выполнен  UPDATE- оператор

   int   n_records  =  stat.getUpdateCount ();

  ...

}

## Слайд 25 — Порядок выполнения запроса

Анализ и разбор полученного выражения

Компиляция в некоторый промежуточный код, специфический для каждого конкретного сервера

Выполнение кода в режиме интерпретации

24

## Слайд 26 — java.sql.PreparedStatement

Позволяет использовать запросы с параметрами

Позволяет сократить время выполнения последующих запросов

Параметры указываются знаком «?»

25

PreparedStatement  stat =  connection.prepareStatement (

  "SELECT \* FROM  my_table  WHERE F1 = ?");

stat.setString (1, " MyString ");

ResultSet   rs  =  stat.executeQuery ();

## Слайд 27 — java.sql.ResultSet

Методы навигации first() ,   last() ,   next() ,   previous() , …

Методы получения значений getInt () ,   getFloat () ,   getString () , …

Методы модификации значений updateString () ,   updateBoolean () , …

Методы управления записями insertRow () ,   deleteRow () ,   …

26

## Слайд 28 — Информация о метаданных

Метаданные набора данных ResultSet   rs  =  stat.executeQuery ( sqlString ); ResultSetMetaData   rsmd  =  rs.getMetaData ();

Метаданные источника данных DatabaseMetaData   dbmd  =  connection.getMetadata ()

27

## Слайд 29 — Транзакции

В транзакции участвует только один источник данных

Транзакции обеспечивает  JDBC- совместимый источник данных

Методы управления транзакциями определены в интерфейсе  java.sql.Connection

28

## Слайд 30 — Управление транзакциями

public   void   setAutoCommit (    boolean   autoCommit )

public   void   commit ()

public   void   rollback ()

public   void   rollback (    Savepoint   savepoint )

public   Savepoint   setSavepoint (    String   name )

public   void   releaseSavepoint (    Savepoint   savepoint )

29

## Слайд 31 — Типы данных

30

| JDBC Type | Java Type            |
|-----------|----------------------|
| CHAR      | String               |
| VARCHAR   | String               |
| NUMERIC   | java.math.BigDecimal |
| BOOLEAN   | boolean              |
| INTEGER   | int                  |
| FLOAT     | double               |
| BINARY    | byte\[\]             |
| DATE      | java.sql.Date        |
| TIME      | java.sql.Time        |
| BLOB      | java.sql.Blob        |

## Слайд 32 — Прочие особенности

Интерфейс  CallableStatement   используется при работе с хранимыми процедурами

Соединения и результаты запросов следует закрывать

Существуют исключения  java.sql.SQLException

31

## Слайд 33 — Entity Persistence Jakarta Persistence

Занятие  5.2.2

## Слайд 34 — План занятия

33

Технология  Entity Persistence

Классы сущностей

Наследование сущностей

Менеджеры сущностей

Запросы к сущностям

## Слайд 35 — Основные идеи

Написание кода для работы с базой можно сильно автоматизировать

Соотношение между данными в базе и объектами

Добавление гибкости при работе с БД

34

## Слайд 36 — Пример класса

35

import  javax.persistence . \* ;

@Entity

@Table(name = "ARTISTS")

public class Artists implements  Serializable  {

   @Id

   @Column(name = "ID")

  private Integer id;

  @Column(name = "NAME")

  private String name;

   public Artists() {   }

   public Integer  getId () {   return id;   }

   public String  getName () {   return name; }

  public void  setName (String name) {   this.name = name;   }

}

## Слайд 37 — Пример использования класса

36

import java.util.\*;

import javax.ejb.Stateless;

import javax.persistence. \* ;

@Stateless

public class LocalGetterBean implements LocalGetterLocal {

  @PersistenceContext

  private EntityManager em;

  public String getArtistName(Integer id) {

    Artist artist = em.find(Artist.class, id);

    return artist.getName();

  }

}

## Слайд 38 — Entity Persistence

Entity –  это легковесный объект в рамках модуля  персистентности

Обычно сущность представляет собой таблицу в РБД, а экземпляр – конкретную строку с таблице

Основной элемент сущности – ее класс

могут также использоваться  вспомогательные классы

37

## Слайд 39 — Entity Persistence

Состояние сущности, обладающее  персистентностью , представляется в виде:

персистентных полей

персистентных свойств (в стиле  JavaBeans)

Привязка к таблице производится с помощью специальных аннотаций

Привязка полей и свойств производится с помощью специальных аннотаций

38

## Слайд 40 — Класс сущности

Класс должен быть помечен аннотацией  @ javax.persistence.Entity

Должен иметь публичный или защищенный конструктор без параметров

Класс может иметь другие конструкторы

Сам класс и его элементы, используемые в механизме  персистентности , не могут быть помечены как  final

39

## Слайд 41 — Класс сущности

Если экземпляры будут использоваться в качестве параметров удаленных методов, то класс должен быть подготовлен к  сериализации

Классы сущностей могут расширять как обычные классы, так и классы сущностей

Обычные классы могут расширять классы сущностей

Поля, участвующие в механизме  персистентности , не могут быть публичными

40

## Слайд 42 — Доступ к данным

Осуществляется через поля (изнутри класса) или через методы доступа (изнутри и снаружи класса)

Методы доступа должны представлять собой свойства в стиле  JavaBeans

Типы полей и свойств ограничены (это очевидно следует из соответствия типов  Java  типам БД)

Другие классы сущностей являются корректными типами полей и свойств

Если поле или свойство имеет вид коллекции, то допускается использование типизированных коллекций

41

## Слайд 43 — Привязка таблицы

Имя таблицы может быть определено автоматически

Если имя класса не совпадает с именем таблицы, используется аннотация  @Table

Если класс представляет две таблицы, используется аннотация  @ SecondaryTable

Если класс представляет более двух таблиц, используется аннотация  @ SecondaryTables

42

## Слайд 44 — Примеры привязки таблиц

43

@Entity

public class Customer { ... }

@Entity

@Table(name="DLVY_SVC")

public class  DeliveryService  { ... }

@Entity

@Table(name="EMPL")

@ SecondaryTable (name="EMP_SALARY",

      pkJoinColumns =@ PrimaryKeyJoinColumn (name="EMP_ID",

      referencedColumnName ="ID"))

public class Employee implements  Serializable  { ... }

## Слайд 45 — Примеры привязки таблиц

44

@Entity

@Table(name="EJB_ORDER_PART")

@ SecondaryTable (name="EJB_ORDER_PART_DETAIL",

   pkJoinColumns ={

    @ PrimaryKeyJoinColumn (name="PARTNUMBER",

                     referencedColumnName ="PARTNUMBER"),

    @ PrimaryKeyJoinColumn (name="REVISION",

                     referencedColumnName ="REVISION")

   })

public class Part {

...

}

## Слайд 46 — Привязка полей и свойств

Имя столбца может быть определено автоматически

Если имя столбца не совпадает с именем поля или свойства, то применяется аннотация  @Column

Персистентными считаются все поля и свойства, не помеченные аннотацией  @Transient   или модификатором  transient

45

## Слайд 47 — Аннотация  @Column

name Имя столбца

по умолчанию – имя поля или свойства

table Имя таблицы

по умолчанию – основная таблица сущности

columndefinition Выражение создания столбца в БД

46

## Слайд 48 — Аннотация  @Column

insertable ,  updatable Параметры участия в изменении таблицы

По умолчанию  true

nullable ,  unique Параметры столбца

По умолчанию  true ,  false

length ,  precision ,  scale Дополнительные параметры столбца

По умолчанию 255, 0, 0

47

## Слайд 49 — Примеры привязки полей   и свойств

48

...

private Integer age;

@Column(name = "NAME")

private String name;

@Column(name="DESC",   columnDefinition ="CLOB NOT NULL",

         table="EMP_DETAIL")

@Lob

public String  getDescription () { return description; }

@Column(name="ORDER_COST", updatable=false,

         precision=12, scale=2)

public  BigDecimal   getCost () { return cost; }

...

## Слайд 50 — Автоматическая проверка значений полей

Над полем или методом свойства можно разместить аннотацию, ограничивающую возможные значения поля

Попытка тем или иным способом изменить значение на несоответствующее приведёт к выбросу исключения  javax.validation.ConstraintViolationException

49

@Column(name = "AGE")

@Min(0)

@Max(20)

private Short age;

## Слайд 51 — Виды ограничений

| Ограничение | Описание | Пример |
|----|----|----|
| @ AssertFalse | Значение поля или свойства должно быть ложным | @ AssertFalse   boolean   isUnsupported ; |
| @AssertTrue | Значение поля или свойства должно быть истинным | @ AssertTrue   boolean   isActive ; |
| @ DecimalMax | Значение поля  или свойства должно быть вещественным числом меньшим или равным указанному числу | @ DecimalMax ("30.00") BigDecimal  discount; |
| @ DecimalMin | Значение поля  или свойства должно быть вещественным числом большим или равным указанному числу | @ DecimalMin ("5.00") BigDecimal  discount; |

50

## Слайд 52 — Виды ограничений

| Ограничение | Описание | Пример |
|----|----|----|
| @Digits | Значение поля или свойства должно быть числом в заданном диапазоне  (указывается общее число знаков и число знаков после запятой) | @Digits(integer=6, fraction=2)  BigDecimal  price; |
| @Max | Значение поля  или свойства должно быть целым числом меньшим или равным указанному числу | @Max(10)  int  quantity; |
| @Min | Значение поля  или свойства должно быть целым числом большим или равным указанному числу | @Min(5)  int  quantity; |

51

## Слайд 53 — Виды ограничений

| Ограничение | Описание | Пример |
|----|----|----|
| @Future | Значение поля или свойства должно быть датой в будущем | @Future  Date  eventDate ; |
| @Past | Значение поля или свойства должно быть датой в прошлом | @Past  Date birthday; |
| @Pattern | Значение поля или свойства должно соответствовать  регулярному выражению, указанному как параметр  regexp | @Pattern( regexp ="\\(\\d{3}\\)\\d{3}-\\d{4}") String  phoneNumber ; |

52

## Слайд 54 — Виды ограничений

| Ограничение | Описание | Пример |
|----|----|----|
| @ NotNull | Значение поля или свойства не должно быть  null | @ NotNull   String username; |
| @Null | Значение поля или свойства должно быть  null | @Null  String  unusedString ; |
| @Size | Для поля или свойства вычисляется размерность, которая не должны выходить  за заданные границы. Для строк – длина, для коллекций и карт – количество элементов, для массивов – размерность массива. Параметры опциональны. | @Size(min=2, max=240) String  briefMessage ; |

53

## Слайд 55 — Включаемые классы

Описывают дополнительные поля и свойства

Помечаются аннотацией  @Embeddable

Поле этого типа в классе сущности помечается аннотацией  @Embedded

Поля и свойства включаемого класса сохраняются вместе с полями и свойствами основного класса

54

## Слайд 56 — Первичный ключ

Класс сущности обязан иметь первичный ключ

Простой ключ – одно поле или свойство

Составной ключ – набор полей или свойств

Возможные типы первичного ключа

Примитивные типы и их обертки

String

java.util.Date   и  java.sql.Date

Простой ключ помечается аннотацией  @Id

55

## Слайд 57 — Примеры простого первичного ключа

56

@Entity

public class Artists implements  Serializable  {

   @Id

   @Column(name = "ID")

  private Integer id;

  ...

}

@Entity

public class Customer implements  Serializable  {

  private Long id;

  @Id

  public Long  getId () {

    return id;

   }

  ...

}

## Слайд 58 — Составной первичный ключ

Элементы ключа могут иметь те же типы, что и простой первичный ключ

Составной ключ описывается с помощью вспомогательного класса

Класс первичного ключа указывается с помощью аннотации  @ IdClass , помещаемой на класс сущности

Способы использования составного ключа:

В классе сущности поля «простых» типов получают аннотацию  @Id

В классе сущности поле типа первичного ключа получает аннотацию  @ EmbeddedId ,  а сам класс ключа должен иметь аннотацию  @Embeddable

57

## Слайд 59 — Класс составного первичного ключа

Должен быть публичным

Поля и свойства должны быть публичными или защищенными

Должен содержать публичный конструктор без параметров

Должен быть  сериализуемым

Должен содержать корректно реализованные методы  equals()   и  hashCode ()

58

## Слайд 60 — Пример   класса составного первичного ключа

59

public final class  LineItemKey  implements  Serializable  {

   public Integer  orderId ;

   public  int   itemId ;

   public  LineItemKey () {}

   public  boolean  equals(Object  otherOb ) {

     if (this ==  otherOb ) {return true; }

     if (!( otherOb   instanceof   LineItemKey )) {return false; }

     LineItemKey  other = ( LineItemKey )  otherOb ;

     return (( orderId ==null   ?   other.orderId ==null   :

         orderId.equals ( other.orderId ) ) &&  ( itemId  ==  other.itemId ) );

  }

   public  int   hashCode () {

     return (( orderId ==null?0:orderId.hashCode())  ^  (( int )  itemId ) );

  }

   public String  toString () {   return "" +  orderId  + "-" +  itemId ;  }

}

## Слайд 61 — Пример   использования класса составного первичного ключа

60

@ IdClass ( order.entity.LineItemKey.class )

@Entity

public class  LineItem  {

   @Id

   public  int   getItemId () {

     return  itemId ;

  }

   @Id

   @Column(name="ORDERID",  nullable =false,            insertable =false, updatable=false)

   public Integer  getOrderId () {

     return  orderId ;

  }

  ...

}

## Слайд 62 — Пример   использования класса составного первичного ключа

61

@ IdClass ( order.entity.LineItemKey.class )

@Entity

public class  LineItem  {

   @ EmbeddedId

  private  LineItemKey   liPK ;

   ...

}

@Embeddable

public final class  LineItemKey     implements  Serializable  {

 ...

}

## Слайд 63 — Связь между сущностями

Виды связей:

По количеству участников

Один к одному

Один ко многим

Многие к одному

Многие ко многим

По навигации

Однонаправленные

Двунаправленные

Типы ссылок:

Типы других сущностей

Коллекции (в т.ч. типизированные) ссылок на другие сущности

62

## Слайд 64 — Аннотации связей  между сущностями

Указание вида связи:

@ OneToOne

@ OneToMany

@ ManyToOne

@ ManyToMany

Указание полей связи:

@ JoinColumn

@ JoinColumns

@ JoinTable

Аннотации вида связи имеют свойство  cascade , определяющее распространение действий по связи :

ALL

MERGE

PERSIST

REFRESH

REMOVE

63

## Слайд 65 — Параметр  fetch  аннотаций связи

Определяет стратегию загрузки связанных объектов

FetchType.EAGER

Связанные объекты загружаются сразу

Потенциальная ошибка при сложных иерархических структурах

FetchType.LAZY

Связанные объекты загружаются при первом обращении к ним

Потенциальная ошибка при передаче объектов сущностей за пределы контекста

Значения по умолчанию

@ OneToOne  –  FetchType.EAGER

@ OneToMany  –  FetchType.LAZY

@ ManyToOne  –  FetchType.EAGER

@ ManyToMany  –  FetchType.LAZY

64

## Слайд 66 — Пример   описания связей между сущностями

65

@ OneToOne (optional=false,  mappedBy =" customerRecord ")

public Customer  getCustomer () { return customer; }

@ OneToMany (cascade= CascadeType.ALL ,  mappedBy ="customer")

public Set\<Order\>  getOrders () { return orders; }

@ ManyToOne

@ JoinColumn (name="CUST_ID",  nullable =false)

public Customer  getCustomer () { return customer; }

@ ManyToMany

@ JoinTable (name="CUST_PHONE",   joinColumns =

     @ JoinColumn (name="CUST_ID",  referencedColumnName ="ID"),

   inverseJoinColumns =

     @ JoinColumn (name="PHONE_ID",  referencedColumnName ="ID")

)

public Set\< PhoneNumber \>  getPhones () { return phones; }

## Слайд 67 — Наследование

Класс сущности может наследовать от обычного класса

Класс сущности может наследовать от класса сущности

Имеет место полиморфизм…

Обычный класс может наследовать от класса сущности

Классы сущностей могут быть как конкретными, так и абстрактными

66

## Слайд 68 — Простой класс в иерархии

Простой родительский класс

Наследуется и состояние, и поведение

Состояние не является персистентным

Простой дочерний класс

Наследует и состояние, и поведение

Не может участвовать в персистентных операциях и отношениях

67

## Слайд 69 — Mapped  Superclass

«Абстрактный» класс с точки зрения БД

Не привязан к таблице

Определяет структуру сущности

Не является сущностью

Используется для задания структуры, общей для ряда сущностей

Позволяет полиморфным образом обращаться к различным сущностям

Помечается аннотацией  @ MappedSuperclass

68

## Слайд 70 — Пример   Mapped  Superclass

69

@ MappedSuperclass

public class Employee {

  @Id

  protected Integer  empId ;

  protected Integer version;

  @ ManyToOne  @ JoinColumn (name="ADDR")

  protected Address  address ;

  public Integer  getEmpId () { ... }

  public void  setEmpId (Integer id) { ... }

  public Address  getAddress () { ... }

  public void  setAddress (Address  addr ) { ... }

}

## Слайд 71 — Пример   наследования от   Mapped  Superclass

70

//  Таблица  FTEMPLOYEE  (по умолчанию)

@Entity

public class  FTEmployee  extends Employee {

   //  Поле   empId   привязывается к  FTEMPLOYEE.EMPID

   //  Поле  version  привязывается к  FTEMPLOYEE.VERSION

   //  Поле  address  привязывается к  FTEMPLOYEE.ADDR  fk

   //  Столбец  FTEMPLOYEE.SALARY

   protected Integer salary;

   public  FTEmployee () {}

   public Integer  getSalary () { ... }

   public void  setSalary (Integer salary) { ... }

}

## Слайд 72 — Наследование сущностей

Для иерархии указывается стратегия наследования

Вид стратегии указывается аннотацией  @ Inheritance  корневого класса иерархии

Параметр аннотации  strategy   может принимать значения:

SINGLE_TABLE

TABLE_PER_CLASS

JOINED

71

## Слайд 73 — Стратегия Single Table per Class

Все классы в иерархии работают с одной и той же таблицей в БД

Используется по умолчанию

Требует наличия в таблице особого столбца, описывающего, каким подклассом описывается данная строка

«Особый» столбец помечается аннотацией  @ DiscriminatorColumn

72

## Слайд 74 — Стратегия Table per Concrete Class

Каждый конкретный класс связан с отдельной таблицей в БД

Все (даже унаследованные) поля и свойства класса отображаются на столбцы именной этой таблицы

Иной смысл полиморфизма

Может быть не реализована в контейнере

73

## Слайд 75 — Стратегия Joined Subclass

Каждый следующий класс в иерархии добавляет новые поля, отображающиеся на столбцы новой таблицы

Это требует наличия связывающих внешних ключей в таблице

Еще один смысл полиморфизма

При работе требует выполнения операции соединения таблиц

Некоторые контейнеры требуют указания столбца для хранения типа сущности в корневой таблице (по аналогии с  Single Table per Class )

74

## Слайд 76 — Менеджеры сущностей

Контекст  персистентности  – пространство, в котором создаются, хранятся и удаляются сущности

Взаимодействие с контекстом обеспечивает  менеджер сущностей

Реализует интерфейс  javax.persistence.EntityManager

Существует два вида менеджеров сущности

75

## Слайд 77 — Container-Managed Entity   Managers

Контекст и его сущности автоматически участвуют в глобальных транзакциях  JTA

В рамках транзакции предоставляется доступ к одному и тому же контексту

Получение доступа к менеджеру

76

@ PersistenceContext

EntityManager   em ;

## Слайд 78 — Application-Managed Entity   Managers

Приложение само создает менеджеров сущности и соответствующие контексты

Менеджеры и контексты не участвуют в глобальных транзакциях

Получение доступа к менеджеру

77

@ PersistenceUnit

EntityManagerFactory   emf ;

EntityManager   em  =  emf.createEntityManager ();

## Слайд 79 — Поиск данных по значению первичного ключа

Используется метод  find()   менеджера сущностей

Требуется ссылка на описание класса сущности

Требуется значение класса первичного ключа

78

@ PersistenceContext

private  EntityManager   em ;

public   void   enterOrder ( int   custID ,  Order   newOrder ) {

   Customer   cust  =  em.find ( Customer.class ,  custID );

   cust.getOrders (). add ( newOrder );

   newOrder.setCustomer ( cust );

}

## Слайд 80 — Внесение сущностей в контекст

Используется метод  persist()   менеджера сущностей

Операция может быть каскадной, если таковое свойство было указано при описании связи

79

@ PersistenceContext

private  EntityManager   em ;

...

public   LineItem   createLineItem ( Order   order ,   Product   product ,  int   quantity ) {

   LineItem   li  =  new   LineItem ( order ,  product ,  quantity );

   order.getLineItems (). add ( li );

   em.persist ( li );

   return   li ;

}

## Слайд 81 — Удаление сущности из контекста

Используется метод  remove()   менеджера сущностей

Операция может быть каскадной, если таковое свойство было указано при описании связи

80

public   void   removeOrder ( Integer   orderId ) {

   try  {

     Order   order  =  em.find ( Order.class ,  orderId );

     em.remove ( order );   

  }

  ...

## Слайд 82 — Взаимодействие с источником данных

При завершении транзакций данные сохраняются автоматически

Удаленные из контекста сущности удаляются из БД

Можно синхронизировать состояние данных принудительно, вызвав метод  flush()   менеджера сущностей

Можно восстановить состояние   объекта из базы данных с помощью метода  refresh()

81

## Слайд 83 — Жизненный цикл сущности

Состояния:

New

Managed

Detached

Removed

При переходах вызываются методы

Аннотации для методов

@ PrePersist

@ PostPersist

@ PreRemove

@ PostRemove

@ PreUpdate

@ PostUpdate

@ PostLoad

82

## Слайд 84 — Модуль  персистентности

Определяет набор классов сущностей, управляемых менеджером

Этот набор сущностей представляет данные из одного источника

Каждый модуль должен иметь уникальное в области видимости имя

Описывается модуль в файле  persistence.xml

Модуль может либо включаться в  ejb -jar  или в  war  ( тогда  persistence.xml   находится обычно в каталоге  META-INF)

Модуль может быть оформлен как отдельный  jar,  который может быть включен в  WAR  или  EAR

83

## Слайд 85 — Пример  persistence.xml

84

\<? xml   version= "1.0"  encoding= "UTF-8"?\>

\<persistence version="2.0" xmlns="http://java.sun.com/xml/ns/persistence" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:schemaLocation="http://java.sun.com/xml/ns/persistence http://java.sun.com/xml/ns/persistence/persistence_2_0.xsd"\>

  \< persistence-unit   name ="EApp5-ejbPU"  transaction-type ="JTA"\>

     \<provider\> org.eclipse.persistence.jpa.PersistenceProvider \</provider\>

    \< jta-data-source \> jdbc / TestDataSource \</ jta-data-source \>

    \< class \> entity.Test \</ class \>

    \< exlude-unlisted-classes \> true \</ exlude-unlisted-classes \>

     \<properties\>

      \<property name=" eclipselink.ddl -generation"

                 value="drop-and-create-tables"/\>

    \</properties\>

  \</ persistence-unit \>

\</ persistence \>

## Слайд 86 — Запросы

Для создания запросов предназначен метод  createQuery ()   менеджера сущностей

Используется язык  Java Persistence Query Language

85

public   List   findWithName ( String   name ) {

   return   em.createQuery (

    "SELECT  c  FROM  Customer   c  WHERE  c.name   LIKE:custName ")

    . setParameter (" custName ",  name )

    . setMaxResults (10)

    . getResultList ();

}

## Слайд 87 — JPQL

Оперирует над абстрактной схемой

Таблицы – это сущности

Столбцы – это поля сущностей

В запросах можно указывать параметры

Именованные -  : paramName

Нумерованные - ? number

Виды запросов

Select (SELECT, FROM, WHERE, GROUP BY, HAVING, ORDER BY)

Update (UPDATE, WHERE)

Delete (DELETE, WHERE)

86

## Слайд 88 — Именованные запросы

Для класса сущности можно заранее создать готовые запросы, чтобы не утруждать пользователя разбором схемы

Для этого применяется аннотация класса сущности  @ NamedQuery

87

@ NamedQuery (

   name= " findAllCustomersWithName ",

    query= "SELECT  c  FROM  Customer   c  WHERE  c.name  LIKE : custName "

)

...

customers  =  em.createNamedQuery (" findAllCustomersWithName ")

  . setParameter (" custName ", " Smith ")

  . getResultList ();

## Слайд 89 — Критерии ( Criteria API)

Позволяют строить запросы к базе без написания  JPQL- выражений

Также оперируют над абстрактной схемой

Имена полей можно указывать:

Явно в виде строки ( string-based )

С помощью класса метамодели

Генерируется средствами реализации  EntityPersistence

Можно его использовать статически

Есть динамический способ получить к нему доступ

88

## Слайд 90 — Простой пример запроса

89

EntityManager   em  = ...;

CriteriaBuilder   cb  =  em.getCriteriaBuilder ();

CriteriaQuery \<Pet\>  cq  =  cb.createQuery ( Pet.class );

Root\<Pet\> pet =  cq.from ( Pet.class );

cq.select (pet);

TypedQuery \<Pet\> q =  em.createQuery ( cq );

List\<Pet\>  allPets  =  q.getResultList ();

SELECT p FROM Pet p

## Слайд 91 — Еще  примеры запросов

90

CriteriaQuery \<Pet\>  cq  =  cb.createQuery ( Pet.class );

Root\<Pet\> pet =  cq.from ( Pet.class );

Date  firstDate  = new Date(...);

Date  secondDate  = new Date(...);  cq.where ( cb.between ( pet.get ( Pet\_.birthday ),  firstDate ,  secondDate ));

CriteriaQuery \<Pet\>  cq  =  cb.createQuery ( Pet.class );

Root\<Pet\> pet =  cq.from ( Pet.class );

cq.where ( cb.equal ( pet.get (Pet\_.name), "Fido")

  .and( cb.equal ( pet.get ( Pet\_.color ), "brown")));

CriteriaQuery \<Pet\>  cq  =  cb.createQuery ( Pet.class );

Root\<Pet\> pet =  cq.from ( Pet.class );

cq.groupBy ( pet.get ( Pet\_.color ));  cq.having (cb.in( pet.get ( Pet\_.color )).value("brown").value("red"));

## Слайд 92 — Спасибо за внимание!

## Слайд 93 — Дополнительные источники

JavaSE  Technologies – Database \[ Электронный ресурс \]. –  Режим доступа:  https://www.oracle.com/java/technologies/javase/javase-tech-database.html , дата доступа:  31 . 10 .20 23 .

JDBC Tutorial \[ Электронный ресурс \] . – Режим доступа:  http://www.tutorialspoint.com/jdbc/index.htm , дата доступа:  31 .1 0 .20 23 .

JavaEE  at Glance \[ Электронный ресурс \] . – Режим доступа:  http://www.oracle.com/technetwork/java/javaee/overview/index.html , дата доступа:  24 .1 0 .20 23 .

The Jakarta EE Tutorial. Part VIII: Persistence   \[ Электронный ресурс \] . – Режим доступа:  https://eclipse-ee4j.github.io/jakartaee-tutorial/#persistence , доступ:  31 .1 0 .20 23 .

Jakarta Persistence Website \[ Электронный ресурс \]. –  Режим доступа:  https://github.com/jakartaee/persistence , доступ:  31 .10.2023.
