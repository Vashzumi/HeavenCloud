# ---------------------------------------------------------------------------
# Regras do R8 (release). O R8 remove o que nenhum código usa; estas regras protegem o que é
# usado "por fora" (código nativo, reflexão de bibliotecas).
# ---------------------------------------------------------------------------

# TDLib: o código nativo (JNI) cria os objetos e lê/grava os campos pelo NOME. Não pode remover nem renomear nada.
-keep class org.drinkless.tdlib.** { *; }
-keepclasseswithmembernames class * { native <methods>; }

# Decodificador HEIC/AVIF por software (JNI).
-keep class com.radzivon.bartoshyk.avif.coder.** { *; }

# Não renomeia classes/métodos: mantém enums, nomes salvos e relatórios de erro legíveis.
# O ganho de tamanho vem de remover código e recursos não usados, não de encurtar nomes.
-dontobfuscate

# Avisos comuns de anotações que não existem em tempo de execução (inofensivos).
-dontwarn javax.annotation.**
-dontwarn org.checkerframework.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
