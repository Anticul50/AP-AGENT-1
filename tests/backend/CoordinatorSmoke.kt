import ai.accesspower.mobile.BackendCoordinator
import java.util.concurrent.CountDownLatch
fun main(){val c=BackendCoordinator();val started=CountDownLatch(1);val release=CountDownLatch(1);check(c.submit{started.countDown();release.await()});started.await();repeat(8){check(c.submit{})};check(!c.submit{});release.countDown();c.close();check(!c.submit{});println("queue capacity and shutdown checks passed")}
