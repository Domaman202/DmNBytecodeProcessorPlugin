package com.example;

public class TestClass {
    
    public int add(int a, int b) {
        return a + b;
    }
    
    public String getName() {
        return "TestClass";
    }
    
    public static void main(String[] args) {
        TestClass tc = new TestClass();
        System.out.println(tc.add(2, 3));
        System.out.println(tc.getName());
    }
}
