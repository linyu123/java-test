package com.example.usermanagement.other;

import com.example.usermanagement.entity.Car;

import java.lang.ref.WeakReference;

/**
 * @ClassName TestWorkReference
 * @Description todo
 * @Author xinfazhang
 * @Date 2025/10/15 11:43
 * @Version 1.0
 */
public class TestWeakReference {


    public static void main(String[] args) {
        Car car = new Car(2.0d,"green");

        WeakReference<Car> weakReference = new WeakReference<>(car);

        int i = 0;
        for(;;) {
            if(weakReference.get() != null) {
                System.out.println("Object is alive for " + i + "loop" +  weakReference);
                i++;
            }else {
                System.out.println("weakReference.get() == null");
                break;
            }

            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

        }
    }

}
