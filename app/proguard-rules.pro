# Mantém informações de linha para relatórios de erro no Google Play Console
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserva os nomes do enum OrdenacaoItem persistidos no Room
-keep enum com.listaapp.domain.model.OrdenacaoItem { *; }
