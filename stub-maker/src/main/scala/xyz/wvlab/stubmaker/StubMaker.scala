package xyz.wvlab.stubmaker

import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes
import org.objectweb.asm.Handle
import org.objectweb.asm.Label

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.SimpleFileVisitor
import java.nio.file.FileVisitResult
import java.nio.file.attribute.BasicFileAttributes

@main def stubMaker(in: String, out: String): Unit =
  val inRoot = Paths.get(in)
  val outRoot = Paths.get(out)

  Files.walkFileTree(
    inRoot,
    new SimpleFileVisitor[Path]:
      override def visitFile(file: Path, attrs: BasicFileAttributes) =
        if file.toString.endsWith(".class") then
          stripClass(file, inRoot, outRoot)
        FileVisitResult.CONTINUE
  )

def stripClass(file: Path, inRoot: Path, outRoot: Path): Unit =
  val bytes = Files.readAllBytes(file)
  val reader = ClassReader(bytes)
  val writer = ClassWriter(ClassWriter.COMPUTE_MAXS)
  reader.accept(
    StripClassVisitor(writer),
    ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES
  )

  val target = outRoot.resolve(inRoot.relativize(file))
  Files.createDirectories(target.getParent)
  Files.write(target, writer.toByteArray)

class StripClassVisitor(writer: ClassWriter)
    extends ClassVisitor(Opcodes.ASM9, writer):
  override def visitMethod(
      access: Int,
      name: String,
      desc: String,
      sig: String,
      excs: Array[String]
  ) =
    val mv = super.visitMethod(access, name, desc, sig, excs)
    val concrete = mv != null
      && (access & Opcodes.ACC_ABSTRACT) == 0
      && (access & Opcodes.ACC_NATIVE) == 0
    if concrete then MethodStripper(mv) else mv

class MethodStripper(delegate: MethodVisitor)
    extends MethodVisitor(Opcodes.ASM9, delegate):
  override def visitCode(): Unit =
    super.visitCode()
    mv.visitTypeInsn(Opcodes.NEW, "java/lang/RuntimeException")
    mv.visitInsn(Opcodes.DUP)
    mv.visitLdcInsn("Our implementation is in another castle!")
    mv.visitMethodInsn(
      Opcodes.INVOKESPECIAL,
      "java/lang/RuntimeException",
      "<init>",
      "(Ljava/lang/String;)V",
      false
    )
    mv.visitInsn(Opcodes.ATHROW)

  // format: off
  override def visitInsn(opcode: Int): Unit = ()
  override def visitIntInsn(opcode: Int, operand: Int): Unit = ()
  override def visitVarInsn(opcode: Int, index: Int): Unit = ()
  override def visitTypeInsn(opcode: Int, tpe: String): Unit = ()
  override def visitFieldInsn(opcode: Int, owner: String, name: String, desc: String): Unit = ()
  override def visitMethodInsn(opcode: Int, owner: String, name: String, desc: String, isInterface: Boolean): Unit = ()
  override def visitInvokeDynamicInsn(name: String, desc: String, bsm: Handle, bsmArgs: Object*): Unit = ()
  override def visitJumpInsn(opcode: Int, label: Label): Unit = ()
  override def visitLabel(label: Label): Unit = ()
  override def visitLdcInsn(value: Any): Unit = ()
  override def visitIincInsn(index: Int, increment: Int): Unit = ()
  override def visitTableSwitchInsn(min: Int, max: Int, dflt: Label, labels: Label*): Unit = ()
  override def visitLookupSwitchInsn(dflt: Label, keys: Array[Int], labels: Array[Label]): Unit = ()
  override def visitMultiANewArrayInsn(desc: String, dims: Int): Unit = ()
  override def visitTryCatchBlock(start: Label, end: Label, handler: Label, tpe: String): Unit = ()
  override def visitLocalVariable(name: String, desc: String, sig: String, start: Label, end: Label, index: Int): Unit = ()
  override def visitLineNumber(line: Int, start: Label): Unit = ()
  override def visitMaxs(maxStack: Int, maxLocals: Int): Unit = super.visitMaxs(0, 0)
  // format: on
