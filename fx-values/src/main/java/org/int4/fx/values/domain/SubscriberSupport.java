package org.int4.fx.values.domain;

final class SubscriberSupport {

  static void report(Throwable failure) {
    Thread thread = Thread.currentThread();

    thread.getUncaughtExceptionHandler().uncaughtException(thread, failure);
  }

  private SubscriberSupport() {
  }
}
