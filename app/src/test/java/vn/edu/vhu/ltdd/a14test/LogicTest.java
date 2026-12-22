package vn.edu.vhu.ltdd.a14test;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
public class LogicTest {
 @Test public void weightedNormal(){assertEquals(6.6,DiemUtil.trungBinhCoTrongSo(new double[]{8,6},new double[]{.3,.7}),.001);}
 @Test public void weightedNotOne(){assertEquals(7.5,DiemUtil.trungBinhCoTrongSo(new double[]{10,0},new double[]{3,1}),.001);}
 @Test public void weightedRound(){assertEquals(6.67,DiemUtil.trungBinhCoTrongSo(new double[]{10,5},new double[]{1,2}),.001);}
 @Test public void weightedLargeFiniteWeights(){assertEquals(7.5,DiemUtil.trungBinhCoTrongSo(new double[]{10,5},new double[]{Double.MAX_VALUE,Double.MAX_VALUE}),.001);}
 @Test public void weightedEmpty(){assertThrows(IllegalArgumentException.class,()->DiemUtil.trungBinhCoTrongSo(new double[]{},new double[]{}));}
 @Test public void weightedNull(){assertThrows(IllegalArgumentException.class,()->DiemUtil.trungBinhCoTrongSo(null,new double[]{1}));}
 @Test public void weightedLength(){assertThrows(IllegalArgumentException.class,()->DiemUtil.trungBinhCoTrongSo(new double[]{5},new double[]{1,2}));}
 @Test public void weightedZero(){assertThrows(IllegalArgumentException.class,()->DiemUtil.trungBinhCoTrongSo(new double[]{5},new double[]{0}));}
 @Test public void weightedNegative(){assertThrows(IllegalArgumentException.class,()->DiemUtil.trungBinhCoTrongSo(new double[]{5},new double[]{-1}));}
 @Test public void weightedNan(){assertThrows(IllegalArgumentException.class,()->DiemUtil.trungBinhCoTrongSo(new double[]{Double.NaN},new double[]{1}));}
 @Test public void classificationBoundaries(){double[] d={0,4.99,5,6.99,7,7.99,8,8.99,9,10};String[] n={"Yếu","Yếu","Trung bình","Trung bình","Khá","Khá","Giỏi","Giỏi","Xuất sắc","Xuất sắc"};for(int i=0;i<d.length;i++)assertEquals(n[i],DiemUtil.xepLoai(d[i]));}
 @Test public void classificationInvalid(){for(double d:new double[]{-1,11,Double.NaN,Double.POSITIVE_INFINITY})assertThrows(IllegalArgumentException.class,()->DiemUtil.xepLoai(d));}
 @Test public void countNull(){assertEquals(0,DiemUtil.demDat(null));}
 @Test public void countPass(){assertEquals(2,DiemUtil.demDat(Arrays.asList(null,4.99,5.0,10.0)));}
 @Test public void percentThird(){assertEquals(33.3,DiemUtil.tiLeDat(Arrays.asList(5.0,0.0,0.0)),.001);}
 @Test public void percentEmpty(){assertEquals(0,DiemUtil.tiLeDat(Collections.emptyList()),0);}
 @Test public void studentOwnId(){assertNull(ValidateUtil.kiemTraMaSv("221A010953"));}
 @Test public void studentShort(){assertNotNull(ValidateUtil.kiemTraMaSv("123"));}
 @Test public void studentSymbols(){assertNotNull(ValidateUtil.kiemTraMaSv("221!010953"));}
 @Test public void studentNull(){assertNotNull(ValidateUtil.kiemTraMaSv(null));}
 @Test public void nameVietnamese(){assertNull(ValidateUtil.kiemTraHoTen(" Trịnh  Thanh Toàn "));}
 @Test public void nameSingle(){assertNotNull(ValidateUtil.kiemTraHoTen("Toàn"));}
 @Test public void nameDigit(){assertNotNull(ValidateUtil.kiemTraHoTen("Toàn 1"));}
 @Test public void emailOptional(){assertNull(ValidateUtil.kiemTraEmail(""));}
 @Test public void emailValid(){assertNull(ValidateUtil.kiemTraEmail("toan@example.com"));}
 @Test public void emailMalformed(){for(String e:new String[]{"a@b","a@@b.com","a@.com","a@b."})assertNotNull(ValidateUtil.kiemTraEmail(e));}
 @Test public void gradeComma(){assertNull(ValidateUtil.kiemTraDiem("8,5"));}
 @Test public void gradeBoundaries(){assertNull(ValidateUtil.kiemTraDiem("0"));assertNull(ValidateUtil.kiemTraDiem("10"));}
 @Test public void gradeInvalid(){for(String d:new String[]{"","tám","NaN","Infinity","-1","10.1"})assertNotNull(ValidateUtil.kiemTraDiem(d));}
}
