package library.service;

/** Ödünç kayıtları için id üretir. Arayüz olduğu için testte sabit id'ler verilebilir. */
public interface IdGenerator {

    String nextId();
}
