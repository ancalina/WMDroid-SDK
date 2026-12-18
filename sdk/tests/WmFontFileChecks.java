package me.ancal.wmdroid.sdk;
import java.io.*;
import java.util.Arrays;
public final class WmFontFileChecks {
 private static int cases;
 private static final int[] TTF={0x636d6170,0x68656164,0x6d617870,0x676c7966,0x6c6f6361};
 private static byte[] font(int kind,int[] tags)throws IOException{
  ByteArrayOutputStream bytes=new ByteArrayOutputStream();DataOutputStream out=new DataOutputStream(bytes);
  out.writeInt(kind);out.writeShort(tags.length);out.write(new byte[6]);
  int directory=12+16*tags.length;
  for(int i=0;i<tags.length;i++){out.writeInt(tags[i]);out.writeInt(0);out.writeInt(directory+i);out.writeInt(1);}
  out.write(new byte[tags.length]);return bytes.toByteArray();
 }
 private static byte[] word(byte[] source,int offset,int value){byte[] b=source.clone();for(int i=0;i<4;i++)b[offset+i]=(byte)(value>>>(24-i*8));return b;}
 private static void verify(byte[] data,boolean accepted)throws Exception{
  boolean streamed=true;try{WmFontFile.validate(new DataInputStream(new ByteArrayInputStream(data)),data.length);}catch(IOException invalid){streamed=false;}
  File file=File.createTempFile("wmdroid-font-validator-",".font");boolean backed=true;
  try{try(FileOutputStream out=new FileOutputStream(file)){out.write(data);}try{WmFontFile.validate(file);}catch(IOException invalid){backed=false;}}
  finally{if(!file.delete())throw new AssertionError("Owned fixture cleanup");}
  if(streamed!=accepted||backed!=accepted)throw new AssertionError("SFNT case "+cases+" expected="+accepted+" stream="+streamed+" file="+backed);cases++;
 }
 public static void main(String[] args)throws Exception{
  byte[] valid=font(0x00010000,TTF);verify(valid,true);
  verify(font(0x4f54544f,new int[]{0x636d6170,0x68656164,0x6d617870,0x43464620}),true);
  verify(font(0x4f54544f,new int[]{0x636d6170,0x68656164,0x6d617870,0x43464632}),true);
  verify(new byte[11],false);verify(word(valid,0,0x74746366),false);
  byte[] count=valid.clone();count[4]=count[5]=0;verify(count,false);
  count=valid.clone();count[4]=1;count[5]=1;verify(count,false);
  verify(Arrays.copyOf(valid,12),false);
  verify(word(valid,28,TTF[0]),false);
  verify(word(valid,24,0),false);verify(word(valid,20,91),false);
  verify(word(valid,20,valid.length+1),false);verify(word(valid,24,Integer.MAX_VALUE),false);
  verify(word(valid,20,-1),false);verify(word(valid,24,-1),false);
  verify(word(valid,12,0x6e616d65),false);verify(word(valid,60,0x6e616d65),false);
  verify(font(0x4f54544f,TTF),false);verify(font(0x00010000,new int[]{0x636d6170,0x68656164,0x6d617870,0x43464620}),false);
  try{WmFontFile.validate(new DataInputStream(new ByteArrayInputStream(valid)),WmFontFile.MAX_BYTES+1L);throw new AssertionError("Oversize accepted");}catch(IOException expected){cases++;}
  try{WmFontFile.validate(new DataInputStream(new ByteArrayInputStream(Arrays.copyOf(valid,90))),valid.length);throw new AssertionError("Truncated stream accepted");}catch(IOException expected){cases++;}
  System.out.println("PASS "+cases+" SFNT file/stream boundary cases");
 }
}
