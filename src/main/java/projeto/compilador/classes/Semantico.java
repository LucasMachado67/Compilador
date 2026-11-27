package projeto.compilador.classes;

import java.util.Stack;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.HashSet;

public class Semantico implements Constants {
    
   //registros semanticos
   private StringBuilder  codigoObjeto = new StringBuilder();
   private Stack<String>  pilhaTipos = new Stack<>();

   private String operadorRelacional;
   private Map<String, String> variaveisDeclaradas = new LinkedHashMap<>();
   private Set<String> variaveisUtilizadas = new HashSet<>();
   private Map<String, Integer> posicoesDeclaracao = new LinkedHashMap<>();
   private String identificadorAtual;
   private String tipoIdentificadorAtual;
   private int posicaoIdentificadorAtual = -1;
   private Stack<String> pilhaRotulos = new Stack<>();
   private int contadorRotulo = 0;
   private boolean acessandoVetor = false;

   public void executeAction(int action, Token token) throws SemanticError {
      System.out.println("Acao #"+action+", Token: "+token);

      switch (action) {
         case 101: acao101(); break;
         case 102: acao102(); break;
         case 103: acao103(token); break;
         case 104: acao104(); break;
         case 105: acao105(token); break;
         case 106: acao106(); break;
         case 107: acao107(); break;
         case 108: acao108(); break;
         case 109: acao109(); break;
         case 110: acao110(token); break;
         case 111: acao111(); break;
         case 112: acao112(); break;
         case 113: acao113(); break;
         case 114: acao114(token); break;
         case 115: acao115(); break;
         case 116: acao116(); break;
         case 117: acao117(); break;
         case 118: acao118(); break;
         case 119: acao119(); break;
         case 120: acao120(token); break;
         case 121: acao121(token); break;
         case 122: acao122(); break;
         case 123: acao123(); break;
         case 124: acao124(); break;
         case 125: acao125(); break;
         case 126: acao126(); break;
         case 127: acao127(token); break;
         case 128: acao128(token); break;
         case 129: acao129(token); break;
         case 130: acao130(token); break;
         case 131: acao131(); break;
         case 132: acao132(); break;
         case 133: acao133(); break;
         case 134: acao134(); break;
         default:  throw new SemanticError("Acao semantica nao implementada: " + action);
      }
   }


   private void acao101() {
      codigoObjeto.append(".assembly extern mscorlib {}\n");
      codigoObjeto.append(".assembly _codigo_objeto{}\n");
      codigoObjeto.append(".module _codigo_objeto.exe\n");
      codigoObjeto.append("\n");
      codigoObjeto.append(".class public _codigo_objeto{\n");
      codigoObjeto.append(".method static public void _principal(){\n");
      codigoObjeto.append(".entrypoint\n");
}

   private void acao102() throws SemanticError {
      // Toda variável declarada precisa aparecer como destino de atribuição
      // (ação #106) ou como destino de uma leitura (ação #108).
      for (String nome : variaveisDeclaradas.keySet()) {
         if (!variaveisUtilizadas.contains(nome)) {
            int posicao = posicoesDeclaracao.getOrDefault(nome, -1);
            throw new SemanticError(
               nome + " identificador declarado, não utilizado",
               posicao
            );
         }
      }

      codigoObjeto.append("ret\n");
      codigoObjeto.append("}\n");
      codigoObjeto.append("}");
   }
   
   private void acao103(Token token) {
      identificadorAtual = token.getLexeme();
      tipoIdentificadorAtual = obterTipo(token);
      posicaoIdentificadorAtual = token.getPosition();
   }

   private void acao104() {
      variaveisDeclaradas.put(identificadorAtual, tipoIdentificadorAtual);
      posicoesDeclaracao.put(identificadorAtual, posicaoIdentificadorAtual);
   }

   private void acao105(Token token) {
      String tamanho = token.getLexeme();
      variaveisDeclaradas.put(identificadorAtual, tipoIdentificadorAtual + "[]");
      posicoesDeclaracao.put(identificadorAtual, posicaoIdentificadorAtual);

      codigoObjeto.append("ldc.i4 " + tamanho + "\n");
      codigoObjeto.append("newarr " + obterTipoCLR(tipoIdentificadorAtual) + "\n");
      codigoObjeto.append("stloc " + identificadorAtual + "\n");
   }
   
   private void acao106() {
      pilhaTipos.pop();
      // A variável do lado esquerdo de uma atribuição conta como utilizada.
      variaveisUtilizadas.add(identificadorAtual);
      String tipoBase = obterTipoBase(tipoIdentificadorAtual);

      if ("int64".equals(tipoBase)) {
         codigoObjeto.append("conv.i8\n");
      }

      if (acessandoVetor) {
         codigoObjeto.append(instrucaoStelem(tipoBase) + "\n");
         acessandoVetor = false;
      } else {
         codigoObjeto.append("stloc " + identificadorAtual + "\n");
      }
   }

   private void acao107() {
      acessandoVetor = true;
      codigoObjeto.append("ldloc " + identificadorAtual + "\n");
   }

   private void acao108() {
      // A variável informada em um comando de entrada conta como utilizada.
      variaveisUtilizadas.add(identificadorAtual);
      String tipoBase = obterTipoBase(tipoIdentificadorAtual);

      codigoObjeto.append("call string [mscorlib]System.Console::ReadLine()\n");

      switch (tipoBase) {
         case "int64":
            codigoObjeto.append(
               "call int64 [mscorlib]System.Int64::Parse(string)\n"
            );
            break;
         case "float64":
            codigoObjeto.append(
               "call float64 [mscorlib]System.Double::Parse(string)\n"
            );
            break;
         case "bool":
            codigoObjeto.append(
               "call bool [mscorlib]System.Boolean::Parse(string)\n"
            );
            break;
         case "string":
            break;
         default:break;
      }

      if (acessandoVetor) {
         codigoObjeto.append(instrucaoStelem(tipoBase) + "\n");
         acessandoVetor = false;
      } else {
         codigoObjeto.append("stloc " + identificadorAtual + "\n");
      }
   }

   private void acao109() {
      String tipo = pilhaTipos.pop();
      if ("int64".equals(tipo)) {
         codigoObjeto.append("conv.i8\n");
      }
      codigoObjeto.append("call void [mscorlib]System.Console::Write(" + tipo + ")\n");
    }

   private void acao110(Token token) {
      pilhaTipos.pop();
      String rotulo = novoRotulo();
      pilhaRotulos.push(rotulo);

      if ("isTrueDo".equals(token.getLexeme())) {
         codigoObjeto.append("brfalse " + rotulo + "\n");
      } else {
         codigoObjeto.append("brtrue " + rotulo + "\n");
      }
   }

   private void acao111() {
      String rotulo = pilhaRotulos.pop();
      codigoObjeto.append(rotulo + ":\n");
   }

   private void acao112() {
      String rotuloFim = novoRotulo();
      codigoObjeto.append("br " + rotuloFim + "\n");

      String rotuloAlternativo = pilhaRotulos.pop();
      codigoObjeto.append(rotuloAlternativo + ":\n");

      pilhaRotulos.push(rotuloFim);
   }

   private void acao113() {
      String rotuloInicio = novoRotulo();
      codigoObjeto.append(rotuloInicio + ":\n");
      pilhaRotulos.push(rotuloInicio);
   }

   private void acao114(Token token) {
      pilhaTipos.pop();
      String rotuloFim = novoRotulo();
      pilhaRotulos.push(rotuloFim);

      if ("isTrueDo".equals(token.getLexeme())) {
         codigoObjeto.append("brfalse " + rotuloFim + "\n");
      } else {
         codigoObjeto.append("brtrue " + rotuloFim + "\n");
      }
   }

   private void acao115() {
      String rotuloFim = pilhaRotulos.pop();
      String rotuloInicio = pilhaRotulos.pop();

      codigoObjeto.append("br " + rotuloInicio + "\n");
      codigoObjeto.append(rotuloFim + ":\n");
   }

    private void acao116(){
      String t1 = pilhaTipos.pop();
      String t2 = pilhaTipos.pop();
      pilhaTipos.push("bool");
      codigoObjeto.append("and\n");
    }

    private void acao117(){
      String t1 = pilhaTipos.pop();
      String t2 = pilhaTipos.pop();
      pilhaTipos.push("bool");
      codigoObjeto.append("or\n");
    }

   private void acao118() {
      pilhaTipos.push("bool");
      codigoObjeto.append("ldc.i4.1\n");
   }

   private void acao119() {
      pilhaTipos.push("bool");
      codigoObjeto.append("ldc.i4.0\n");
   }

   private void acao120(Token token) throws SemanticError {
      String tipo = pilhaTipos.isEmpty() ? "" : pilhaTipos.peek();

      if (!"bool".equals(tipo)) {
         int posicao = token == null ? -1 : token.getPosition();
         throw new SemanticError(
            "tipo incompatível em operador lógico not",
            posicao
         );
      }

      pilhaTipos.pop();
      pilhaTipos.push("bool");
      codigoObjeto.append("ldc.i4.1\n");
      codigoObjeto.append("xor\n");
   }

   private void acao121(Token token) {

      operadorRelacional = token.getLexeme();

      String tipo = pilhaTipos.peek();

      if (tipo.equals("int64")) {
         pilhaTipos.pop();
         pilhaTipos.push("float64");
      }
}

   private void acao122(){

      String t1 = pilhaTipos.pop();
      String t2 = pilhaTipos.pop();


      switch (operadorRelacional) {

         case "=":
               codigoObjeto.append("ceq\n");
               break;

         case "<>":
               codigoObjeto.append("ceq\n");
               codigoObjeto.append("ldc.i4.0\n");
               codigoObjeto.append("ceq\n");
               break;

         case ">":
               codigoObjeto.append("cgt\n");
               break;

         case "<":
               codigoObjeto.append("clt\n");
               break;

         default:
               break;
      }

      pilhaTipos.push("bool");

      operadorRelacional = null;
   }

   private void acao123() {
      String tipo1 = pilhaTipos.pop();
      String tipo2 = pilhaTipos.pop();
      if ("int64".equals(tipo1) && "int64".equals(tipo2)) {
         pilhaTipos.push("int64");
      } else {
         pilhaTipos.push("float64");
      }
      codigoObjeto.append("add\n");
   }

   private void acao124() {
      String tipo1 = pilhaTipos.pop();
      String tipo2 = pilhaTipos.pop();
      if ("int64".equals(tipo1) && "int64".equals(tipo2)) {
         pilhaTipos.push("int64");
      } else {
         pilhaTipos.push("float64");
      }
      codigoObjeto.append("sub\n");
   }

   private void acao125() {
      String tipo1 = pilhaTipos.pop();
      String tipo2 = pilhaTipos.pop();
      if ("int64".equals(tipo1) && "int64".equals(tipo2)) {
         pilhaTipos.push("int64");
      } else {
         pilhaTipos.push("float64");
      }
      codigoObjeto.append("mul\n");
   }

   private void acao126() {
      String tipo1 = pilhaTipos.pop();
      String tipo2 = pilhaTipos.pop();
      pilhaTipos.push("float64");
      codigoObjeto.append("div\n");
   }

   private void acao127(Token token) {

      String nome = token.getLexeme();

      String tipo = variaveisDeclaradas.get(nome);

      codigoObjeto.append("ldloc " + nome + "\n");
      if ("int64".equals(tipo)){
         codigoObjeto.append("conv.r8\n");
      }
      pilhaTipos.push(tipo);
   }

   private void acao128(Token token) {
     pilhaTipos.push("int64");
     codigoObjeto.append("ldc.i8 " + token.getLexeme() + "\n");
     codigoObjeto.append("conv.r8\n");
   }

   private void acao129(Token token){
      pilhaTipos.push("float64");
      codigoObjeto.append("ldc.r8 " + token.getLexeme() + "\n");
   }

   private void acao130(Token token){
      pilhaTipos.push("string");
      codigoObjeto.append("ldstr " + token.getLexeme() + "\n");
   }
 
   private void acao131() {
      String tipo = pilhaTipos.pop();
      if ("int64".equals(tipo)) {
         pilhaTipos.push("int64");
      } else {
         pilhaTipos.push("float64");
      }	  
   }     

   private void acao132() {
      String tipo = pilhaTipos.pop();
      if ("int64".equals(tipo)) {
         pilhaTipos.push("int64");
      } else {
         pilhaTipos.push("float64");
      }	
      codigoObjeto.append("ldc.i8 -1\n");
      codigoObjeto.append("conv.r8\n");
      codigoObjeto.append("mul\n");
   }

   private void acao133() {
      pilhaTipos.pop();
      String tipoVetor = pilhaTipos.pop();
      String tipoBase = obterTipoBase(tipoVetor);

      codigoObjeto.append("conv.i4\n");
      codigoObjeto.append(instrucaoLdelem(tipoBase) + "\n");

      if ("int64".equals(tipoBase)) {
         codigoObjeto.append("conv.r8\n");
      }

      pilhaTipos.push(tipoBase);
   }

   private void acao134() {
      pilhaTipos.pop(); 
      codigoObjeto.append("conv.i4\n");
   }
	
   public String getCodigoObjeto() {
      String codigo = codigoObjeto.toString();
      String marcador = ".entrypoint\n";
      int posicao = codigo.indexOf(marcador);

      if (posicao == -1) {
         return codigo.toString();
      }

      posicao += marcador.length();

      return codigo.substring(0, posicao)
            + gerarDeclaracoesLocais() + codigo.substring(posicao);
   }

   private String obterTipo(Token token){
      switch (token.getId()) {
         case t_int:
               return "int64";

         case t_float:
               return "float64";

         case t_string:
               return "string";

         case t_bool:
               return "bool";

         default:return "";
      }
   }

   private String gerarDeclaracoesLocais() {

      if (variaveisDeclaradas.isEmpty()) {
         return "";
      }

      StringBuilder locais = new StringBuilder();

      locais.append(".locals(");

      int indice = 0;

      for (Map.Entry<String, String> variavel :
               variaveisDeclaradas.entrySet()) {

         if (indice > 0) {
               locais.append(", ");
         }

         locais.append(
               variavel.getValue() + " " + variavel.getKey()
         );

         indice++;
      }

      locais.append(")\n");

      return locais.toString();
   }

   private String novoRotulo() {
      contadorRotulo++;
      return "L" + contadorRotulo;
   }

   private String obterTipoCLR(String tipo) {
      switch (tipo) {
         case "int64":   return "[mscorlib]System.Int64";
         case "float64": return "[mscorlib]System.Double";
         case "bool":    return "[mscorlib]System.Boolean";
         case "string":  return "[mscorlib]System.String";
         default:        return "";
      }
   }

   private String obterTipoBase(String tipo) {
      return tipo.replace("[]", "");
   }

   private String instrucaoStelem(String tipoBase) {
      switch (tipoBase) {
         case "int64":   return "stelem.i8";
         case "float64": return "stelem.r8";
         case "bool":    return "stelem.i4";
         case "string":  return "stelem.ref";
         default:        return "";
      }
   }  

   private String instrucaoLdelem(String tipoBase) {
      switch (tipoBase) {
         case "int64":   return "ldelem.i8";
         case "float64": return "ldelem.r8";
         case "bool":    return "ldelem.i4";
         case "string":  return "ldelem.ref";
         default:        return "";
      }
   }
}