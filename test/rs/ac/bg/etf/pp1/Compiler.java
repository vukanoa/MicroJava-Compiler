package rs.ac.bg.etf.pp1;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

import java_cup.runtime.Symbol;

import org.apache.log4j.Logger;
import org.apache.log4j.xml.DOMConfigurator;

import rs.ac.bg.etf.pp1.ast.*;
import rs.ac.bg.etf.pp1.util.Log4JUtils;
import rs.etf.pp1.mj.runtime.Code;
import rs.etf.pp1.symboltable.*;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;

public class Compiler {

	static {
		DOMConfigurator.configure(Log4JUtils.instance().findLoggerConfigFile());
		Log4JUtils.instance().prepareLogFile(Logger.getRootLogger());
	}
	
	public static void main(String[] args) throws Exception {
		
		Logger log = Logger.getLogger(Compiler.class);
		
		Reader reader = null;
		try {
			File sourceCode = new File("test/program.mj");
			log.info("Compiling source file: " + sourceCode.getAbsolutePath());
			
			reader = new BufferedReader(new FileReader(sourceCode));
			Yylex lexer = new Yylex(reader);
			
			MJParser parser = new MJParser(lexer);
	        Symbol symbol = parser.parse();  // Ovde se formira AST(Abstract Syntax Tree)
	        
	        Program program = (Program)(symbol.value);
	        
			// Ispis AST
	        log.info(program.toString(""));

			
			// Inicijalizujemo Tabelu Simbola
			Tab.init();
			Struct boolType = new Struct(Struct.Bool);
			Obj boolObj = Tab.insert(Obj.Type, "bool", boolType);
			boolObj.setAdr(-1);   // Zbog konzistencije
			boolObj.setLevel(-1); // Zbog konzistencije
			
			
			// Moramo da stavimo fppos polje na 1 za one default-ne metode
			List<String> default_universe_methods = new ArrayList<>();
			default_universe_methods.add("chr");
			default_universe_methods.add("ord");
			default_universe_methods.add("len");
			
			for (String curr_meth : default_universe_methods)
			{
			    for (Obj obj_node : Tab.find(curr_meth).getLocalSymbols()) // Tab.find(curr_meth) finds an Obj node and then from it we take LocalSymbols
			    {
			        obj_node.setFpPos(1);
			    }
			}
			
			
			// Semanticka Analiza
			SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer();
			program.traverseBottomUp(semanticAnalyzer);
			
			
			// Ispis Tabele Simbola
			log.info("\n\n");
			log.info("####################################################################");
			log.info("###################### SYMBOL_TABLE INFO ###########################");
			log.info("####################################################################");
			Tab.dump();
			
			
			log.info("\n\n");
			log.info("####################################################################");
			log.info("############################## AST INFO ############################");
			log.info("####################################################################");
			
			if( ! parser.errorDetected && semanticAnalyzer.correctlyPassed()){
			    // IV Faza
			    File objFile = new File("test/program.obj");
			    if (objFile.exists())
			        objFile.delete();
			    
			    CodeGenerator codeGenerator = new CodeGenerator();
			    program.traverseBottomUp(codeGenerator);
			    
			    Code.dataSize = semanticAnalyzer.nVars;
			    Code.mainPc = codeGenerator.getMainPC();
			    
			    Code.write(new FileOutputStream(objFile));
			    
			    
				log.info("Parsiranje i Generisanje kOda je KOMPLETNO I USPESNO zavrseno!");
			}
			else{
				log.error("Parsiranje (ili Generisanje kOda) je NEUSPESNO zavrseno!");
			}
			
		} 
		finally {
			if (reader != null) try { reader.close(); } catch (IOException e1) { log.error(e1.getMessage(), e1); }
		}

	}
	
	
}
