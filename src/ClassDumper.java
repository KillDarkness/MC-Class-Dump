package dump;

import java.io.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.objectweb.asm.*;

public class ClassDumper {

    public static class ClassInfo {
        public String name;
        public String simpleName;
        public String superClass;
        public List<String> interfaces = new ArrayList<>();
        public String packageName;
        public boolean isInterface;
        public int access;
        public List<FieldInfo> fields = new ArrayList<>();
        public List<MethodInfo> methods = new ArrayList<>();
    }

    public static class FieldInfo {
        public String name;
        public String descriptor;
        public String type;
        public int access;
        public boolean isStatic;
        public boolean isFinal;
        public boolean isPublic;
    }

    public static class MethodInfo {
        public String name;
        public String descriptor;
        public String returnType;
        public List<String> parameters = new ArrayList<>();
        public int access;
        public boolean isStatic;
        public boolean isPublic;
    }

    public static void dumpAllClasses(File vanillaJar, File outputFile) throws Exception {
        System.out.println("[ClassDumper] Starting dump...");
        System.out.println("[ClassDumper] JAR: " + vanillaJar.getAbsolutePath());
        System.out.println("[ClassDumper] Output: " + outputFile.getAbsolutePath());

        Map<String, ClassInfo> allClasses = new TreeMap<>();
        int totalInJar = 0;

        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(vanillaJar))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                String name = entry.getName();
                if (name.endsWith(".class") && !name.contains("$")) {
                    totalInJar++;
                    byte[] classBytes = readStream(zis);
                    ClassInfo info = parseClass(classBytes, name);
                    if (info != null) {
                        allClasses.put(name, info);
                    }
                }
            }
        }

        System.out.println("[ClassDumper] Total de classes .class no JAR: " + totalInJar);
        System.out.println("[ClassDumper] Classes processadas (sem $): " + allClasses.size());

        generateOutputFile(outputFile, allClasses);

        System.out.println("[ClassDumper] COMPLETO! " + allClasses.size() + " classes processadas");
        System.out.println("[ClassDumper] Arquivo gerado: " + outputFile.getAbsolutePath());
    }

    private static ClassInfo parseClass(byte[] bytes, String entryName) {
        try {
            ClassReader cr = new ClassReader(bytes);
            ClassInfo info = new ClassInfo();

            info.name = entryName.replace(".class", "").replace("/", ".");
            info.simpleName = info.name.substring(info.name.lastIndexOf(".") + 1);
            info.packageName = entryName.contains("/") ?
                entryName.substring(0, entryName.lastIndexOf("/")).replace("/", ".") : "";

            info.superClass = cr.getSuperName();
            info.access = cr.getAccess();
            info.isInterface = (cr.getAccess() & Opcodes.ACC_INTERFACE) != 0;

            for (String iface : cr.getInterfaces()) {
                info.interfaces.add(iface);
            }

            // Parse fields and methods
            ClassReader reader = new ClassReader(bytes);
            reader.accept(new ClassVisitor(Opcodes.ASM9) {
                @Override
                public FieldVisitor visitField(int access, String name, String descriptor, String signature, Object value) {
                    FieldInfo field = new FieldInfo();
                    field.name = name;
                    field.descriptor = descriptor;
                    field.type = descriptorToType(descriptor);
                    field.access = access;
                    field.isStatic = (access & Opcodes.ACC_STATIC) != 0;
                    field.isFinal = (access & Opcodes.ACC_FINAL) != 0;
                    field.isPublic = (access & Opcodes.ACC_PUBLIC) != 0;
                    info.fields.add(field);
                    return super.visitField(access, name, descriptor, signature, value);
                }

                @Override
                public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                    MethodInfo method = new MethodInfo();
                    method.name = name;
                    method.descriptor = descriptor;
                    method.access = access;
                    method.isStatic = (access & Opcodes.ACC_STATIC) != 0;
                    method.isPublic = (access & Opcodes.ACC_PUBLIC) != 0;

                    // Parse return type and parameters
                    Type returnType = Type.getReturnType(descriptor);
                    method.returnType = returnType.getClassName();

                    Type[] argTypes = Type.getArgumentTypes(descriptor);
                    for (Type argType : argTypes) {
                        method.parameters.add(argType.getClassName());
                    }

                    info.methods.add(method);
                    return super.visitMethod(access, name, descriptor, signature, exceptions);
                }
            }, 0);

            return info;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static String descriptorToType(String descriptor) {
        if (descriptor.startsWith("L") && descriptor.endsWith(";")) {
            return descriptor.substring(1, descriptor.length() - 1).replace("/", ".");
        }
        switch (descriptor) {
            case "Z": return "boolean";
            case "B": return "byte";
            case "C": return "char";
            case "S": return "short";
            case "I": return "int";
            case "J": return "long";
            case "F": return "float";
            case "D": return "double";
            case "V": return "void";
            default: return descriptor;
        }
    }

    private static String accessToString(int access) {
        StringBuilder sb = new StringBuilder();
        if ((access & Opcodes.ACC_PUBLIC) != 0) sb.append("public ");
        if ((access & Opcodes.ACC_PRIVATE) != 0) sb.append("private ");
        if ((access & Opcodes.ACC_PROTECTED) != 0) sb.append("protected ");
        if ((access & Opcodes.ACC_STATIC) != 0) sb.append("static ");
        if ((access & Opcodes.ACC_FINAL) != 0) sb.append("final ");
        if ((access & Opcodes.ACC_ABSTRACT) != 0) sb.append("abstract ");
        return sb.toString().trim();
    }

    private static void generateOutputFile(File outputFile, Map<String, ClassInfo> allClasses) throws Exception {
        try (PrintWriter pw = new PrintWriter(new FileWriter(outputFile))) {
            pw.println("================================================================================");
            pw.println("  MINECRAFT 1.8.9 - CLASS DUMP COMPLETO");
            pw.println("  Total de classes: " + allClasses.size());
            pw.println("  Data do dump: " + new java.util.Date());
            pw.println("================================================================================");
            pw.println();

            int classCount = 0;
            for (ClassInfo info : allClasses.values()) {
                classCount++;
                pw.println("################################################################################");
                pw.println("# CLASSE " + classCount + " / " + allClasses.size());
                pw.println("################################################################################");
                pw.println();
                pw.println("NOME COMPLETO: " + info.name);
                pw.println("NOME SIMPLES: " + info.simpleName);
                pw.println("PACOTE: " + info.packageName);
                pw.println("MODIFICADORES: " + accessToString(info.access));
                pw.println("TIPO: " + (info.isInterface ? "INTERFACE" : "CLASS"));
                
                if (info.superClass != null && !info.superClass.equals("java/lang/Object")) {
                    pw.println("SUPERCLASSE: " + info.superClass.replace("/", "."));
                }

                if (!info.interfaces.isEmpty()) {
                    pw.println("INTERFACES IMPLEMENTADAS:");
                    for (String iface : info.interfaces) {
                        pw.println("  - " + iface.replace("/", "."));
                    }
                }

                pw.println();
                pw.println("--------------------------------------------------------------------------------");
                pw.println("CAMPOS (" + info.fields.size() + "):");
                pw.println("--------------------------------------------------------------------------------");
                
                if (info.fields.isEmpty()) {
                    pw.println("  (nenhum campo)");
                } else {
                    for (FieldInfo field : info.fields) {
                        pw.println("  " + accessToString(field.access) + " " + field.type + " " + field.name + ";");
                        pw.println("    Descriptor: " + field.descriptor);
                        if (field.isStatic) pw.println("    [STATIC]");
                        if (field.isFinal) pw.println("    [FINAL]");
                        pw.println();
                    }
                }

                pw.println();
                pw.println("--------------------------------------------------------------------------------");
                pw.println("MÉTODOS (" + info.methods.size() + "):");
                pw.println("--------------------------------------------------------------------------------");
                
                if (info.methods.isEmpty()) {
                    pw.println("  (nenhum método)");
                } else {
                    for (MethodInfo method : info.methods) {
                        String params = String.join(", ", method.parameters);
                        pw.println("  " + accessToString(method.access) + " " + method.returnType + " " + method.name + "(" + params + ");");
                        pw.println("    Descriptor: " + method.descriptor);
                        if (method.isStatic) pw.println("    [STATIC]");
                        if (method.parameters.isEmpty()) {
                            pw.println("    Parâmetros: (nenhum)");
                        } else {
                            pw.println("    Parâmetros:");
                            for (int i = 0; i < method.parameters.size(); i++) {
                                pw.println("      [" + i + "] " + method.parameters.get(i));
                            }
                        }
                        pw.println();
                    }
                }

                pw.println();
                pw.println("================================================================================");
                pw.println();
            }

            pw.println("################################################################################");
            pw.println("# FIM DO DUMP");
            pw.println("################################################################################");
            pw.println();
            pw.println("Total de classes: " + allClasses.size());
            pw.println("================================================================================");
        }
        System.out.println("[ClassDumper] Arquivo gerado: " + outputFile.getName());
    }

    private static byte[] readStream(InputStream is) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int len;
        while ((len = is.read(buf)) > 0) bos.write(buf, 0, len);
        return bos.toByteArray();
    }
}
