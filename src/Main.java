package dump;

import java.io.*;
import java.util.*;

public class Main {

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.err.println("================================================================================");
            System.err.println("  USO: java -cp build:libs/asm-9.9.1.jar dump.Main <versão|all>");
            System.err.println("================================================================================");
            System.err.println();
            System.err.println("  Exemplos:");
            System.err.println("    dump.Main 1.8.9       - Gera dump da versão 1.8.9");
            System.err.println("    dump.Main 1.21.11     - Gera dump da versão 1.21.11");
            System.err.println("    dump.Main all         - Gera dump de TODAS as versões encontradas");
            System.err.println();
            System.exit(1);
        }

        String versionArg = args[0];
        
        String minecraftDir = System.getProperty("user.dir");

        // Se estiver em build/, volta para dump_client
        File current = new File(minecraftDir);
        if (current.getName().equals("build")) {
            minecraftDir = current.getParent();
        }

        File versionsDir = new File(minecraftDir, "versions");
        File dumpsDir = new File(minecraftDir, "dumps");
        
        // Cria pasta dumps se não existir
        if (!dumpsDir.exists()) {
            dumpsDir.mkdirs();
        }
        
        System.out.println("[Main] Diretório: " + minecraftDir);
        System.out.println("[Main] Versões: " + versionsDir.getAbsolutePath());
        System.out.println("[Main] Dumps: " + dumpsDir.getAbsolutePath());
        
        if (versionArg.equalsIgnoreCase("all")) {
            // Processar todas as versões encontradas
            List<String> availableVersions = findAvailableVersions(versionsDir);
            
            if (availableVersions.isEmpty()) {
                System.err.println("[Main] ERRO: Nenhuma versão encontrada em " + versionsDir.getAbsolutePath());
                System.exit(1);
            }
            
            System.out.println("[Main] Versões encontradas: " + availableVersions.size());
            System.out.println();
            
            for (String version : availableVersions) {
                System.out.println("================================================================================");
                System.out.println("  PROCESSANDO VERSÃO: " + version);
                System.out.println("================================================================================");
                System.out.println();
                
                File vanillaJar = findVanillaJar(versionsDir, version);
                if (vanillaJar == null || !vanillaJar.exists()) {
                    System.err.println("[Main] ERRO: JAR da versão " + version + " não encontrado!");
                    continue;
                }
                
                File outputFile = new File(dumpsDir, "dump_class_" + version + ".txt");
                ClassDumper.dumpAllClasses(vanillaJar, outputFile);
                
                System.out.println();
                System.out.println("[Main] Dump da versão " + version + " concluído!");
                System.out.println("[Main] Arquivo: " + outputFile.getAbsolutePath());
                System.out.println();
            }
            
            System.out.println("================================================================================");
            System.out.println("  TODOS OS DUMPS CONCLUÍDOS!");
            System.out.println("================================================================================");
        } else {
            // Processar versão específica
            System.out.println("[Main] Versão alvo: " + versionArg);
            
            File vanillaJar = findVanillaJar(versionsDir, versionArg);
            
            if (vanillaJar == null || !vanillaJar.exists()) {
                System.err.println("[Main] ERRO: JAR do Minecraft " + versionArg + " não encontrado!");
                System.err.println("[Main] Procure em: " + versionsDir.getAbsolutePath());
                System.err.println();
                System.err.println("Versões disponíveis:");
                List<String> availableVersions = findAvailableVersions(versionsDir);
                for (String v : availableVersions) {
                    System.err.println("  - " + v);
                }
                System.exit(1);
            }
            
            System.out.println("[Main] JAR encontrado: " + vanillaJar.getAbsolutePath());
            System.out.println();

            File outputFile = new File(dumpsDir, "dump_class_" + versionArg + ".txt");

            System.out.println("[Main] Iniciando dump...");
            System.out.println();

            ClassDumper.dumpAllClasses(vanillaJar, outputFile);

            System.out.println();
            System.out.println("================================================================================");
            System.out.println("  DUMP CONCLUÍDO!");
            System.out.println("  Arquivo salvo em: " + outputFile.getAbsolutePath());
            System.out.println("================================================================================");
        }
    }

    private static List<String> findAvailableVersions(File versionsDir) {
        List<String> versions = new ArrayList<>();
        
        if (versionsDir.exists() && versionsDir.isDirectory()) {
            File[] dirs = versionsDir.listFiles(File::isDirectory);
            if (dirs != null) {
                for (File dir : dirs) {
                    // Verifica se tem o JAR dentro
                    File jar = new File(dir, dir.getName() + ".jar");
                    if (jar.exists()) {
                        versions.add(dir.getName());
                    }
                }
            }
        }
        
        Collections.sort(versions);
        return versions;
    }

    private static File findVanillaJar(File versionsDir, String version) {
        // Procura em versions/{version}/{version}.jar (prioridade)
        File nestedJar = new File(versionsDir, version + "/" + version + ".jar");
        if (nestedJar.exists()) {
            return nestedJar;
        }

        // Fallback: procura em versions/{version}.jar
        File directJar = new File(versionsDir, version + ".jar");
        if (directJar.exists()) {
            return directJar;
        }

        return null;
    }
}
