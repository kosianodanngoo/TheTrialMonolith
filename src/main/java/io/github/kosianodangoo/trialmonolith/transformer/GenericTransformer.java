package io.github.kosianodangoo.trialmonolith.transformer;

import cpw.mods.modlauncher.LaunchPluginHandler;
import cpw.mods.modlauncher.Launcher;
import cpw.mods.modlauncher.serviceapi.ILaunchPluginService;
import io.github.kosianodangoo.trialmonolith.TheTrialMonolith;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Label;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.*;

public class GenericTransformer {
    static String ENTITY_METHODS = "io/github/kosianodangoo/trialmonolith/transformer/method/EntityMethods";
    public static List<String> exclusivePackages = new ArrayList<>();
    public static List<String> exclusiveInstructionWrappingPackages = new ArrayList<>();
    static boolean initialized = false;
    static boolean tickInjected = false;

    @SuppressWarnings("unused")
    public enum Phase {
        ILaunchPluginServiceBefore, ITransformationService, PostMixin, ILaunchPluginService, ClassFileTransformer
    }

    static {
        initialize();
    }

    public static void initialize() {
        if (initialized) {
            return;
        }
        exclusivePackages.add("io/github/kosianodangoo/trialmonolith/transformer");
        try {
            ILaunchPluginService plugin = new TheTrialMonolithPlugin();

            Field field = Launcher.class.getDeclaredField("launchPlugins");
            field.setAccessible(true);
            LaunchPluginHandler pluginHandler = (LaunchPluginHandler) field.get(Launcher.INSTANCE);
            field = LaunchPluginHandler.class.getDeclaredField("plugins");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, ILaunchPluginService> map = (Map<String, ILaunchPluginService>) field.get(pluginHandler);
            map.put(plugin.name(), plugin);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            TheTrialMonolith.LOGGER.error(e.toString());
        }
        initialized = true;
    }

    public static int transform(Phase phase, ClassNode classNode) {
        if (exclusivePackages.stream().anyMatch(packageName -> classNode.name.startsWith(packageName)))
            return ILaunchPluginService.ComputeFlags.NO_REWRITE;
        boolean modified = false;
        boolean needsFrames = false;

        boolean shouldWrapInsn = exclusiveInstructionWrappingPackages.stream().noneMatch(packageName -> classNode.name.startsWith(packageName));

        for (MethodNode method : classNode.methods) {
            for (AbstractInsnNode insn : method.instructions) {
                if (insn instanceof MethodInsnNode methodInsn) {
                    if ((insn.getOpcode() == Opcodes.INVOKEVIRTUAL || insn.getOpcode() == Opcodes.INVOKEINTERFACE) && shouldWrapInsn) {
                        if (isSameMethod(methodInsn.owner, methodInsn, "net/minecraft/world/entity/LivingEntity", "m_21223_", "getHealth", "()F", false)) {
                            AbstractInsnNode next = methodInsn.getNext();
                            if (next != null && next.getNext() instanceof MethodInsnNode methodInsnNode && methodInsnNode.owner.equals(ENTITY_METHODS)) {
                                continue;
                            }
                            method.instructions.insertBefore(methodInsn, new InsnNode(Opcodes.DUP));
                            InsnList insnList = new InsnList();
                            insnList.add(new InsnNode(Opcodes.SWAP));
                            insnList.add(new MethodInsnNode(Opcodes.INVOKESTATIC, ENTITY_METHODS, "modifyHealth", "(FLnet/minecraft/world/entity/LivingEntity;)F"));
                            method.instructions.insert(methodInsn, insnList);
                            method.maxStack += 1;
                            modified = true;
                        } else if (isSameMethod(methodInsn.owner, methodInsn, "net/minecraft/world/entity/LivingEntity", "m_21224_", "isDeadOrDying", "()Z", false)) {
                            AbstractInsnNode next = methodInsn.getNext();
                            if (next != null && next.getNext() instanceof MethodInsnNode methodInsnNode && methodInsnNode.owner.equals(ENTITY_METHODS)) {
                                continue;
                            }
                            method.instructions.insertBefore(methodInsn, new InsnNode(Opcodes.DUP));
                            InsnList insnList = new InsnList();
                            insnList.add(new InsnNode(Opcodes.SWAP));
                            insnList.add(new MethodInsnNode(Opcodes.INVOKESTATIC, ENTITY_METHODS, "modifyDeadOrDying", "(ZLnet/minecraft/world/entity/LivingEntity;)Z"));
                            method.instructions.insert(methodInsn, insnList);
                            method.maxStack += 1;
                            modified = true;
                        } else if (isSameMethod(methodInsn.owner, methodInsn, "net/minecraft/world/entity/Entity", "m_6084_", "isAlive", "()Z", false)) {
                            AbstractInsnNode next = methodInsn.getNext();
                            if (next != null && next.getNext() instanceof MethodInsnNode methodInsnNode && methodInsnNode.owner.equals(ENTITY_METHODS)) {
                                continue;
                            }
                            method.instructions.insertBefore(methodInsn, new InsnNode(Opcodes.DUP));
                            InsnList insnList = new InsnList();
                            insnList.add(new InsnNode(Opcodes.SWAP));
                            insnList.add(new MethodInsnNode(Opcodes.INVOKESTATIC, ENTITY_METHODS, "modifyAlive", "(ZLnet/minecraft/world/entity/Entity;)Z"));
                            method.instructions.insert(methodInsn, insnList);
                            method.maxStack += 1;
                            modified = true;
                        } else if (isSameMethod(methodInsn.owner, methodInsn, "net/minecraft/world/entity/Entity", "m_240725_", "isRemoved", "()Z", false)) {
                            AbstractInsnNode next = methodInsn.getNext();
                            if (next != null && next.getNext() instanceof MethodInsnNode methodInsnNode && methodInsnNode.owner.equals(ENTITY_METHODS)) {
                                continue;
                            }
                            method.instructions.insertBefore(methodInsn, new InsnNode(Opcodes.DUP));
                            InsnList insnList = new InsnList();
                            insnList.add(new InsnNode(Opcodes.SWAP));
                            insnList.add(new MethodInsnNode(Opcodes.INVOKESTATIC, ENTITY_METHODS, "modifyRemoved", "(ZLnet/minecraft/world/entity/Entity;)Z"));
                            method.instructions.insert(methodInsn, insnList);
                            method.maxStack += 1;
                            modified = true;
                        } else if (isSameMethod(methodInsn.owner, methodInsn, "net/minecraft/world/entity/Entity", "m_146911_", "getRemovalReason", "()Lnet/minecraft/world/entity/Entity$RemovalReason;", false)) {
                            AbstractInsnNode next = methodInsn.getNext();
                            if (next != null && next.getNext() instanceof MethodInsnNode methodInsnNode && methodInsnNode.owner.equals(ENTITY_METHODS)) {
                                continue;
                            }
                            method.instructions.insertBefore(methodInsn, new InsnNode(Opcodes.DUP));
                            InsnList insnList = new InsnList();
                            insnList.add(new InsnNode(Opcodes.SWAP));
                            insnList.add(new MethodInsnNode(Opcodes.INVOKESTATIC, ENTITY_METHODS, "modifyRemovalReason", "(Lnet/minecraft/world/entity/Entity$RemovalReason;Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/entity/Entity$RemovalReason;"));
                            method.instructions.insert(methodInsn, insnList);
                            method.maxStack += 1;
                            modified = true;
                        } else if (phase == Phase.ILaunchPluginServiceBefore &&
                                isSameMethod(classNode.name, method, "net/minecraft/world/level/entity/EntityTickList", "m_156910_", "forEach", "(Ljava/util/function/Consumer;)V", false) &&
                                isSameMethod(methodInsn.owner, methodInsn, "java/util/function/Consumer", "accept", "accept", "(Ljava/lang/Object;)V", true)) {
                            LabelNode skipLabelNode = new LabelNode(new Label());
                            LabelNode endLabelNode = new LabelNode(new Label());
                            InsnList insnListB = new InsnList();
                            insnListB.add(new InsnNode(Opcodes.DUP));
                            insnListB.add(new MethodInsnNode(Opcodes.INVOKESTATIC, ENTITY_METHODS, "shouldOverrideTick", "(Lnet/minecraft/world/entity/Entity;)Z"));
                            insnListB.add(new JumpInsnNode(Opcodes.IFGT, skipLabelNode));
                            InsnList insnListA = new InsnList();
                            insnListA.add(new JumpInsnNode(Opcodes.GOTO, endLabelNode));
                            insnListA.add(skipLabelNode);
                            insnListA.add(new MethodInsnNode(Opcodes.INVOKESTATIC, ENTITY_METHODS, "tickOverride", "(Ljava/util/function/Consumer;Lnet/minecraft/world/entity/Entity;)V"));
                            insnListA.add(endLabelNode);
                            method.instructions.insertBefore(methodInsn, insnListB);
                            method.instructions.insert(methodInsn, insnListA);
                            method.maxStack += 1;
                            modified = true;
                            needsFrames = true;
                        }
                    }
                }
                if (insn.getOpcode() == Opcodes.FRETURN) {
                    if (isSameMethod(classNode.name, method, "net/minecraft/world/entity/LivingEntity", "m_21223_", "getHealth", "()F", false)) {
                        AbstractInsnNode previous = insn.getPrevious();
                        if (previous instanceof MethodInsnNode methodInsnNode && methodInsnNode.owner.equals(ENTITY_METHODS)) {
                            continue;
                        }
                        InsnList insnList = new InsnList();
                        insnList.add(new VarInsnNode(Opcodes.ALOAD, 0));
                        insnList.add(new MethodInsnNode(Opcodes.INVOKESTATIC, ENTITY_METHODS, "modifyHealth", "(FLnet/minecraft/world/entity/LivingEntity;)F"));
                        method.instructions.insertBefore(insn, insnList);
                        method.maxStack += 1;
                        modified = true;
                    }
                } else if (insn.getOpcode() == Opcodes.IRETURN) {
                    if (isSameMethod(classNode.name, method, "net/minecraft/world/entity/LivingEntity", "m_21224_", "isDeadOrDying", "()Z", false)) {
                        AbstractInsnNode previous = insn.getPrevious();
                        if (previous instanceof MethodInsnNode methodInsnNode && methodInsnNode.owner.equals(ENTITY_METHODS)) {
                            continue;
                        }
                        InsnList insnList = new InsnList();
                        insnList.add(new VarInsnNode(Opcodes.ALOAD, 0));
                        insnList.add(new MethodInsnNode(Opcodes.INVOKESTATIC, ENTITY_METHODS, "modifyDeadOrDying", "(ZLnet/minecraft/world/entity/LivingEntity;)Z"));
                        method.instructions.insertBefore(insn, insnList);
                        method.maxStack += 1;
                        modified = true;
                    } else if (isSameMethod(classNode.name, method, "net/minecraft/world/entity/Entity", "m_6084_", "isAlive", "()Z", false)) {
                        AbstractInsnNode previous = insn.getPrevious();
                        if (previous instanceof MethodInsnNode methodInsnNode && methodInsnNode.owner.equals(ENTITY_METHODS)) {
                            continue;
                        }
                        InsnList insnList = new InsnList();
                        insnList.add(new VarInsnNode(Opcodes.ALOAD, 0));
                        insnList.add(new MethodInsnNode(Opcodes.INVOKESTATIC, ENTITY_METHODS, "modifyAlive", "(ZLnet/minecraft/world/entity/Entity;)Z"));
                        method.instructions.insertBefore(insn, insnList);
                        method.maxStack += 1;
                        modified = true;
                    } else if (isSameMethod(classNode.name, method, "net/minecraft/world/entity/Entity", "m_213877_", "isRemoved", "()Z", false)) {
                        AbstractInsnNode previous = insn.getPrevious();
                        if (previous instanceof MethodInsnNode methodInsnNode && methodInsnNode.owner.equals(ENTITY_METHODS)) {
                            continue;
                        }
                        InsnList insnList = new InsnList();
                        insnList.add(new VarInsnNode(Opcodes.ALOAD, 0));
                        insnList.add(new MethodInsnNode(Opcodes.INVOKESTATIC, ENTITY_METHODS, "modifyRemoved", "(ZLnet/minecraft/world/entity/Entity;)Z"));
                        method.instructions.insertBefore(insn, insnList);
                        method.maxStack += 1;
                        modified = true;
                    }
                } else if (insn.getOpcode() == Opcodes.ARETURN) {
                    if (isSameMethod(classNode.name, method, "net/minecraft/world/entity/Entity", "m_146911_", "getRemovalReason", "()Lnet/minecraft/world/entity/Entity$RemovalReason;", false)) {
                        AbstractInsnNode previous = insn.getPrevious();
                        if (previous instanceof MethodInsnNode methodInsnNode && methodInsnNode.owner.equals(ENTITY_METHODS)) {
                            continue;
                        }
                        InsnList insnList = new InsnList();
                        insnList.add(new VarInsnNode(Opcodes.ALOAD, 0));
                        insnList.add(new MethodInsnNode(Opcodes.INVOKESTATIC, ENTITY_METHODS, "modifyRemovalReason", "(Lnet/minecraft/world/entity/Entity$RemovalReason;Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/entity/Entity$RemovalReason;"));
                        method.instructions.insertBefore(insn, insnList);
                        method.maxStack += 1;
                        modified = true;
                    }
                }
            }
            if (isSameMethod(classNode.name, method, "net/minecraft/world/entity/LivingEntity", "m_21223_", "getHealth", "()F", false)) {
                AbstractInsnNode second = method.instructions.getFirst().getNext();
                if (second != null && second.getNext() instanceof MethodInsnNode methodInsnNode && methodInsnNode.owner.equals(ENTITY_METHODS)) {
                    continue;
                }
                needsFrames |= injectHead(method,
                        new MethodInsnNode(Opcodes.INVOKESTATIC, ENTITY_METHODS, "shouldReplaceHealthMethod", "(Lnet/minecraft/world/entity/Entity;)Z", false),
                        new MethodInsnNode(Opcodes.INVOKESTATIC, ENTITY_METHODS, "replaceGetHealth", "(Lnet/minecraft/world/entity/LivingEntity;)F", false),
                        new InsnNode(Opcodes.FRETURN));
                method.maxStack += 1;
                modified = true;
            } else if (isSameMethod(classNode.name, method, "net/minecraft/world/entity/LivingEntity", "m_21224_", "isDeadOrDying", "()Z", false)) {
                AbstractInsnNode second = method.instructions.getFirst().getNext();
                if (second != null && second.getNext() instanceof MethodInsnNode methodInsnNode && methodInsnNode.owner.equals(ENTITY_METHODS)) {
                    continue;
                }
                needsFrames |= injectHead(method,
                        new MethodInsnNode(Opcodes.INVOKESTATIC, ENTITY_METHODS, "shouldReplaceHealthMethod", "(Lnet/minecraft/world/entity/Entity;)Z", false),
                        new MethodInsnNode(Opcodes.INVOKESTATIC, ENTITY_METHODS, "replaceIsDeadOrDying", "(Lnet/minecraft/world/entity/Entity;)Z", false),
                        new InsnNode(Opcodes.IRETURN));
                method.maxStack += 1;
                modified = true;
            } else if (isSameMethod(classNode.name, method, "net/minecraft/world/entity/Entity", "m_6084_", "isAlive", "()Z", false)) {
                AbstractInsnNode second = method.instructions.getFirst().getNext();
                if (second != null && second.getNext() instanceof MethodInsnNode methodInsnNode && methodInsnNode.owner.equals(ENTITY_METHODS)) {
                    continue;
                }
                needsFrames |= injectHead(method,
                        new MethodInsnNode(Opcodes.INVOKESTATIC, ENTITY_METHODS, "shouldReplaceHealthMethod", "(Lnet/minecraft/world/entity/Entity;)Z", false),
                        new MethodInsnNode(Opcodes.INVOKESTATIC, ENTITY_METHODS, "replaceIsAlive", "(Lnet/minecraft/world/entity/Entity;)Z", false),
                        new InsnNode(Opcodes.IRETURN));
                method.maxStack += 1;
                modified = true;
            } else if (isSameMethod(classNode.name, method, "net/minecraft/world/entity/Entity", "m_6087_", "isPickable", "()Z", false)) {
                AbstractInsnNode second = method.instructions.getFirst().getNext();
                if (second != null && second.getNext() instanceof MethodInsnNode methodInsnNode && methodInsnNode.owner.equals(ENTITY_METHODS)) {
                    continue;
                }
                needsFrames |= injectHead(method,
                        new MethodInsnNode(Opcodes.INVOKESTATIC, ENTITY_METHODS, "shouldReplaceIsPickable", "(Lnet/minecraft/world/entity/Entity;)Z", false),
                        new MethodInsnNode(Opcodes.INVOKESTATIC, ENTITY_METHODS, "replaceIsPickable", "(Lnet/minecraft/world/entity/Entity;)Z", false),
                        new InsnNode(Opcodes.IRETURN));
                method.maxStack += 1;
                modified = true;
            } else if (!tickInjected && phase.ordinal() >= 2 && isSameMethod(classNode.name, method, "net/minecraft/server/level/ServerLevel", "m_8793_", "tick", "(Ljava/util/function/BooleanSupplier;)V", false)) {
                InsnList insnList = new InsnList();
                insnList.add(new VarInsnNode(Opcodes.ALOAD, 0));
                insnList.add(new MethodInsnNode(Opcodes.INVOKESTATIC, ENTITY_METHODS, "updateLastTicks", "(Lnet/minecraft/server/level/ServerLevel;)V"));
                method.instructions.insert(insnList);
                method.maxStack += 1;
                tickInjected = true;
                modified = true;
            }
        }

        return !modified ? ILaunchPluginService.ComputeFlags.NO_REWRITE : (needsFrames ? ILaunchPluginService.ComputeFlags.COMPUTE_FRAMES : ILaunchPluginService.ComputeFlags.SIMPLE_REWRITE);
    }

    public static boolean injectHead(MethodNode method, MethodInsnNode judgeMethod, MethodInsnNode replaceMethod, InsnNode returnInsn) {
        Iterator<AbstractInsnNode> iterator = method.instructions.iterator();
        boolean expanded = false;
        while (iterator.hasNext()) {
             expanded |= iterator.next() instanceof FrameNode frameNode && frameNode.getOpcode() == Opcodes.F_NEW;
        }
        LabelNode skipLabelNode = new LabelNode(new Label());
        InsnList insnList = new InsnList();
        insnList.add(new VarInsnNode(Opcodes.ALOAD, 0));
        insnList.add(judgeMethod);
        insnList.add(new JumpInsnNode(Opcodes.IFLE, skipLabelNode));
        insnList.add(new VarInsnNode(Opcodes.ALOAD, 0));
        insnList.add(replaceMethod);
        insnList.add(returnInsn);
        insnList.add(skipLabelNode);
        if (!expanded) {
            insnList.add(new FrameNode(Opcodes.F_SAME, 0, null, 0, null));
        }
        method.instructions.insertBefore(method.instructions.getFirst(), insnList);
        return expanded;
    }

    public static boolean isSameMethod(String owner, MethodInsnNode methodInsn, String superClass, String obfName, String name, String desc, boolean isInterface) {
        if ((!obfName.equals(methodInsn.name) && !name.equals(methodInsn.name)) || !desc.equals(methodInsn.desc)) {
            return false;
        }

        return isSubclass(owner, superClass, isInterface);
    }

    public static boolean isSameMethod(String owner, MethodNode method, String superClass, String obfName, String name, String desc, boolean isInterface) {
        if ((!obfName.equals(method.name) && !name.equals(method.name)) || !desc.equals(method.desc)) {
            return false;
        }

        return isSubclass(owner, superClass, isInterface);
    }

    public static boolean isSubclass(String className, String superClass, boolean isInterface) {
        if (className.equals(superClass) || superClass.equals("java/lang/Object")) {
            return true;
        }

        if (className.equals("java/lang/Object")) {
            return false;
        }

        String currentName = className;

        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

        while (!currentName.equals("java/lang/Object")) {
            try (InputStream is = classLoader.getResourceAsStream(currentName.concat(".class"))) {
                ClassReader classReader = new ClassReader(Objects.requireNonNull(is));
                ClassNode classNode = new ClassNode(Opcodes.ASM9);
                classReader.accept(classNode, ClassReader.SKIP_CODE | ClassReader.SKIP_FRAMES | ClassReader.SKIP_DEBUG);
                currentName = classReader.getSuperName();
                if (currentName.equals(superClass)) {
                    return true;
                }
                if (isInterface) {
                    for (String interfaceName : classReader.getInterfaces()) {
                        if (isSubclass(interfaceName, superClass, true)) {
                            return true;
                        }
                    }
                }
            } catch (Throwable e) {
                TheTrialMonolith.LOGGER.error("Failed to find super Class", e);
                return false;
            }
        }

        return false;
    }
}
