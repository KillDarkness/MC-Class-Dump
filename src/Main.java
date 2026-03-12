package dump;

import java.io.*;
import java.util.*;

public class Main {

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.out.println("================================================================================");
            Logger.info("USO: ./run.sh <versão|all>");
            System.out.println("================================================================================");
            System.out.println();
            Logger.info("Exemplos:");
            Logger.info("  ./run.sh 1.8.9          - Gera dump da versão 1.8.9");
            Logger.info("  ./run.sh 1.21.11        - Gera dump da versão 1.21.11");
            Logger.info("  ./run.sh all            - Gera dump de TODAS as versões encontradas");
            System.out.println();
            System.out.println("--------------------------------------------------------------------------------");
            Logger.info("Comando alternativo:");
            Logger.info("  java -cp build:libs/asm-9.9.1.jar dump.Main <versão|all>");
            System.out.println();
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

        Logger.info("Diretório: " + minecraftDir);
        Logger.info("Versões: " + versionsDir.getAbsolutePath());
        Logger.info("Dumps: " + dumpsDir.getAbsolutePath());

        if (versionArg.equalsIgnoreCase("all")) {
            // Processar todas as versões encontradas
            List<String> availableVersions = findAvailableVersions(versionsDir);

            if (availableVersions.isEmpty()) {
                Logger.error("Nenhuma versão encontrada em " + versionsDir.getAbsolutePath());
                System.exit(1);
            }

            Logger.info("Versões encontradas: " + availableVersions.size());
            Logger.info("");

            for (String version : availableVersions) {
                System.out.println("================================================================================");
                Logger.info("PROCESSANDO VERSÃO: " + version);
                System.out.println("================================================================================");
                Logger.info("");

                File vanillaJar = findVanillaJar(versionsDir, version);
                if (vanillaJar == null || !vanillaJar.exists()) {
                    Logger.error("JAR da versão " + version + " não encontrado!");
                    continue;
                }

                File outputFile = new File(dumpsDir, "dump_class_" + version + ".txt");
                ClassDumper.dumpAllClasses(vanillaJar, outputFile);

                Logger.info("");
                Logger.info("Dump da versão " + version + " concluído!");
                Logger.info("Arquivo: " + outputFile.getAbsolutePath());
                Logger.info("");
            }

            System.out.println("================================================================================");
            Logger.info("TODOS OS DUMPS CONCLUÍDOS!");
            System.out.println("================================================================================");
        } else {
            // Processar versão específica
            Logger.info("Versão alvo: " + versionArg);

            File vanillaJar = findVanillaJar(versionsDir, versionArg);

            if (vanillaJar == null || !vanillaJar.exists()) {
                Logger.error("JAR do Minecraft " + versionArg + " não encontrado!");
                Logger.error("Procure em: " + versionsDir.getAbsolutePath());
                Logger.error("");
                Logger.error("Versões disponíveis:");
                List<String> availableVersions = findAvailableVersions(versionsDir);
                for (String v : availableVersions) {
                    Logger.error("  - " + v);
                }
                System.exit(1);
            }

            Logger.info("JAR encontrado: " + vanillaJar.getAbsolutePath());
            Logger.info("");

            File outputFile = new File(dumpsDir, "dump_class_" + versionArg + ".txt");

            Logger.info("Iniciando dump...");
            Logger.info("");

            ClassDumper.dumpAllClasses(vanillaJar, outputFile);

            Logger.info("");
            System.out.println("================================================================================");
            Logger.info("DUMP CONCLUÍDO!");
            Logger.info("Arquivo salvo em: " + outputFile.getAbsolutePath());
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
