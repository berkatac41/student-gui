# Öğrenci Bilgi Sistemi

Java 17 ve Swing ile hazırlanmış öğrenci ve ders kayıt uygulaması. [Örnek UML diyagramındaki](https://github.com/alptugkarakas1/student-class-diagram) sınıf ilişkilerini temel alır.

![Ders kayıt ekranı](preview.png)

## Çalıştırma

JDK 17 veya üzeri gerekir. Windows üzerinde Baslat.bat dosyasına çift tıklayın. Terminalden çalıştırmak için proje klasöründe şu komutları kullanın.

~~~sh
javac -encoding UTF-8 -d build src/Student.java src/StudentGUI.java Test.java
java -cp build StudentGUI
~~~

## Kullanım

1. Öğrenciyi ve dönemi seçin. Yeni öğrenci için **+ Öğrenci** düğmesini kullanın.
2. Listeden bir ders seçin veya **+ Ders** ile oluşturun. **Kaydet** seçili öğrenciyi derse kaydeder.
3. Tabloda bir satıra tıklayıp not girin veya dersi bırakın.

Aynı dönemde aynı ders iki kez alınamaz. Kontenjan her dönem ayrı tutulur. Dönem sınırı 30 kredidir. Genel ortalama tüm dönemlerde not verilen derslerin kredi ağırlıklı ortalamasıdır. FF ortalamaya sıfır puanla girer ve tamamlanan krediye eklenmez.

Örnek kayıtlar bellekte tutulur. Uygulama yeniden açıldığında değişiklikler sıfırlanır.

## Sınıflar

~~~mermaid
classDiagram
    Person <|-- Student
    Student *-- "1" Address
    Department "1" o-- "0..*" Student
    Student "1" -- "0..*" Enrollment
    Enrollment "0..*" --> "1" Course
    Enrollment --> Grade
    StudentGUI ..> Student
~~~

## Test

Derlemeden sonra aşağıdaki komutla kayıt, kontenjan, dönem, kredi ve ortalama kontrollerini çalıştırın. Başarılı sonuçta OK yazılır.

~~~sh
java -ea -cp build Test
~~~
