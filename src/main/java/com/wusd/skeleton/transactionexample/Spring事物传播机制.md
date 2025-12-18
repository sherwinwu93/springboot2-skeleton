# 什么是事务传播机制

# 传播属性Propagation枚举
- 准备:
```java
public class AService {
  public void A(String name) {
    userService.insertName("A-" + name);
  }
}
public class BService {
  public void B(String name) {
    userService.insertName("B-" + name);
  }
}
```
- 无事务: 
```C
public void mainTest(String name)  {
  // 存入a1
  A(a1);
  childTest(name);
}
public void childTest(String name)  {
  // 存入b1
  B(b1);
  throw new RuntimeException();
  // 存入 b2
  B2(b2);
}
// a1,b1入库,b2不入库
```
- REQUIRED: 
```C
   public void mainTest(String name)  {
        // 存入a1
        A(a1);
        childTest(name);
    }
   @Transactional(propagation = Propagation.REQUIRED)
   public void childTest(String name)  {
        // 存入b1
        B(b1);
       throw new RuntimeException(); 
        B(b2);
    }
    // a1入库,b1~b2不入库: mainTest无事务,childTest有事务
```
```c
   @Transactional(propagation = Propagation.REQUIRED)
   public void mainTest(String name) {
        // 存入a1
        A(a1);
        childTest(name);
    }
   @Transactional(propagation = Propagation.REQUIRED)
   public void childTest(String name) {
        // 存入b1
        B(b1);
       throw new RuntimeException(); 
   }
   // a1~b1不入库, 同一个事务
```
- SUPPORTS:
```c
   public void mainTest(String name) {
        A(a1);
        childTest(name);
    }
   @Transactional(propagation = Propagation.SUPPORTS)
   public void childTest(String name) {
        B(b1);
       throw new RuntimeException(); 
    }
    // a1~b1不入库, 没有事务
```
```javascript
   @Transactional(propagation = Propagation.REQUIRED)
   public void mainTest(String name) {
        A(a1);
        childTest(name);
    }
   @Transactional(propagation = Propagation.SUPPORTS)
   public void childTest(String name) {
        B(b1);
       throw new RuntimeException(); 
       B2(b2);
    }
    // a1~b1不入库, 同一个事务
```
```javascript
   public void mainTest(String name) {
        A(a1);
        childTest(name);
    }
   @Transactional(propagation = Propagation.MANDATORY)
   public void childTest(String name) {
        B(b1);
       throw new RuntimeException(); 
       B2(b2);
    }
    // a1入库, b1不入库, 调用childTest直接报错
```
```javascript
   @Transactional(propagation = Propagation.REQUIRED)
   public void mainTest(String name) {
        A(a1);
        childTest(name);
    }
   @Transactional(propagation = Propagation.MANDATORY)
   public void childTest(String name) {
        B(b1);
       throw new RuntimeException(); 
    }
    // a1~b1不入库, 同一个事务
```
- REQUIREDS_NEW:
```javascript
   public void mainTest(String name) {
        A(a1);
        childTest(name);
    }
   @Transactional(propagation = Propagation.REQUIRES_NEW)
   public void childTest(String name) {
        B(b1);
       throw new RuntimeException(); 
    }
    // a1入库, b1不入库
```
```javascript
   @Transactional(propagation = Propagation.REQUIRED)
   public void mainTest(String name) {
        A(a1);
        childTest(name);
    }
   @Transactional(propagation = Propagation.REQUIRES_NEW)
   public void childTest(String name) {
        B(b1);
       throw new RuntimeException(); 
    }
    // a1~b1不入库, childTest抛出异常,回滚b1; 异常再抛出到父事务,父事务回滚
```
```javascript
   @Transactional(propagation = Propagation.REQUIRED)
   public void mainTest(String name) {
        A(a1);
        try {
               childTest(name);
        } catch (Exception e) {
            e.printStackTrace();
        }   
    }
   @Transactional(propagation = Propagation.REQUIRES_NEW)
   public void childTest(String name) {
        B(b1);
       throw new RuntimeException(); 
    }
    // b1不入库,a1入库, a~b不同事物,b异常被捕获,a不回滚
```
```c
   @Transactional(propagation = Propagation.REQUIRED)
   public void mainTest(String name) {
        A(a1);
        childTest(name);
        throw new RuntimeException();    
    }
   @Transactional(propagation = Propagation.REQUIRES_NEW)
   public void childTest(String name) {
        B(b1);  
        B2(b2);
    }
    // a不入库,b1~b2入库,因为是两个事务
```
- NOT_SUPPORTED:
```c
   public void mainTest(String name) {
        A(a1);
        childTest(name);

    }
   @Transactional(propagation = Propagation.NOT_SUPPORTED)
   public void childTest(String name) {
        B(b1);  
       throw new RuntimeException();  
    }
    // a入库,b入库,因为没事务
```
```c
   @Transactional(propagation = Propagation.REQUIRED)
   public void mainTest(String name) {
        A(a1);
        childTest(name);

    }
   @Transactional(propagation = Propagation.NOT_SUPPORTED)
   public void childTest(String name) {
        B(b1);  
       throw new RuntimeException();  
     }
     // a不入库,b入库,因为a有事务,b无事务
```
- NEVER:
```c 
   public void mainTest(String name) {
        A(a1);
        childTest(name);

    }
   @Transactional(propagation = Propagation.NEVER)
   public void childTest(String name) {
        B(b1);  
       throw new RuntimeException();  
       B2(b2);
    }
    // a1, b1入库,b2不入库
```
```c 
   @Transactional(propagation = Propagation.REQUIRED)
   public void mainTest(String name) {
        A(a1);
        childTest(name);

    }
   @Transactional(propagation = Propagation.NEVER)
   public void childTest(String name) {
        B(b1);  
       throw new RuntimeException();  
    }
    // a1不入库,b1不入库,调用childTest直接异常,mainTest回滚a1
```
- NESTED:
```c
   public void mainTest(String name) {
        A(a1);
        childTest(name);

    }
   @Transactional(propagation = Propagation.NESTED)
   public void childTest(String name) {
        B(b1);  
       throw new RuntimeException();  
    }
    // a1入库,b1不入库,因为childTest新建了个事务
```
- REQUIRED:
```c 
   @Transactional(propagation = Propagation.REQUIRED)
   public void mainTest(String name) {
        A(a1);
        childTest(name);
        throw new RuntimeException();     
    }
   @Transactional(propagation = Propagation.NESTED)
   public void childTest(String name) {
        B(b1);         
       B2(b2);
    }
    // a1~b1~b2不入库,因为主事务异常,导致子事务也回滚
```
```c
   @Transactional(propagation = Propagation.REQUIRED)
   public void mainTest(String name) {
        A(a1);
       try {
            childTest(name);
        } catch (RuntimeException e) {
            e.printStackTrace();
        } 
    }
   @Transactional(propagation = Propagation.NESTED)
   public void childTest(String name) {
       B(b1);         
       B2(b2);
       throw new RuntimeException(); 
    }
    // a1入库, b1~b2不入库,因为子事务异常,主事务不受影响
```
```c 
   @Transactional(propagation = Propagation.REQUIRED)
   public void mainTest(String name) {
        A(a1);
       try {
            childTest(name);
        } catch (RuntimeException e) {
            e.printStackTrace();
        } 
    }
   @Transactional(propagation = Propagation.REQUIRED)
   public void childTest(String name) {
       B(b1);         
       B2(b2);
       throw new RuntimeException(); 
    }
    // a1~b1~b2不入库,因为在同一个事务,抛出异常,则全部回滚
    // 会抛出 Transaction rolled back because it has been marked as rollback-only
```

# 7种传播机制详解

# 总结
- REQUIRED: 默认,所有事务都在同一事务下,出现异常,不管是否捕获异常都全部回滚
  !!!同个类的方法,a无事务,b有事务,a调用b,事务不生效
  会抛出 Transaction rolled back because it has been marked as rollback-only
- SUPPORTS: 没事务则没事务运行,有事务则加入该事务
- MANDATORY: 强制调用方有事务,如果调用方没事务,则报错; 有事务则加入该事务
- NEVER: 如果调用方有事务,则报错. 与MANDATORY相反
- NOT_SUPPORTED: 无论调用方是否有事务,都按非事务执行
- REQUIRED_NEW: 无论调用方是否有事务,都创建新的事务,调用方异常不会影响这个事务
- NESTED: 新建一个子事务,事务执行相互独立,如果调用方有异常,直接回滚
  vs REQUIRED_NEW: NESTED会被父事务影响, REQUIRED_NEW则互相独立
# wusd总结
- REQUIRED: 新建/加入事务,任何其他方法的异常都会回滚所有(Transaction rolled back because it has been marked as rollback-only)
- SUPPORTS: 加入事务或无事务
- MANDATORY: 加入事务(必须有事务)
- NEVER: 必须无事务
- NOT_SUPPORTED: 无事务(无论调用方有无事务)
- REQUIRED_NEW: 新建事务(无论调用方有无事务)
- NESTED: 新建子事务(子事务不影响主事务,主事务影响子事务)
