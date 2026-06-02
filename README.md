# Object pool implementation

Custom object pool implementation with a max capacity of 10 objects. 

The pool allows for efficient reuse of objects, reducing the overhead of creating 
and destroying them frequently. The implementation includes methods for 
acquiring and releasing objects from the pool, as well as handling cases where 
the pool is at maximum capacity. 

This can be particularly useful in scenarios 
where object creation is expensive or when managing a large number of objects 
is necessary.