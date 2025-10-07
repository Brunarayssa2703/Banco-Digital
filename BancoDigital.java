import java.util.*;
import java.time.LocalDateTime;

public class BancoDigital {

    static class Cliente {
        private String nome, cpf;
        public Cliente(String nome, String cpf){this.nome=nome; this.cpf=cpf;}
        public String getNome(){return nome;}
        @Override public String toString(){return nome + " (CPF: "+cpf+")";}
    }

    static class Transacao {
        private String tipo; private double valor; private LocalDateTime data;
        public Transacao(String tipo,double valor){this.tipo=tipo; this.valor=valor; this.data=LocalDateTime.now();}
        @Override public String toString(){return data+" - "+tipo+": R$ "+String.format("%.2f",valor);}
    }

    static abstract class Conta {
        protected Cliente cliente; protected double saldo; protected String numeroConta; protected List<Transacao> historico=new ArrayList<>();
        public Conta(Cliente cliente,String numeroConta){this.cliente=cliente; this.numeroConta=numeroConta;}
        public void depositar(double valor){saldo+=valor; historico.add(new Transacao("Depósito",valor));}
        public void sacar(double valor){if(valor<=saldo){saldo-=valor; historico.add(new Transacao("Saque",valor));}else{System.out.println("Saldo insuficiente!");}}
        public void transferir(Conta destino,double valor){if(valor<=saldo){this.sacar(valor); destino.depositar(valor); historico.add(new Transacao("Transferência p/ "+destino.getNumeroConta(),valor));}else{System.out.println("Saldo insuficiente!");}}
        public void mostrarExtrato(){System.out.println("\n=== Extrato Conta "+numeroConta+" ==="); for(Transacao t:historico){System.out.println(t);} System.out.println("Saldo atual: R$ "+String.format("%.2f",saldo));}
        public abstract void aplicarRendimento();
        public String getNumeroConta(){return numeroConta;}
        public Cliente getCliente(){return cliente;}
    }

    static class ContaCorrente extends Conta {
        public ContaCorrente(Cliente cliente,String numeroConta){super(cliente,numeroConta);}
        @Override public void aplicarRendimento(){System.out.println("Conta corrente não possui rendimento automático.");}
        @Override public String toString(){return "Conta Corrente "+numeroConta+" - Titular: "+cliente.getNome();}
    }

    static class ContaPoupanca extends Conta {
        public ContaPoupanca(Cliente cliente,String numeroConta){super(cliente,numeroConta);}
        @Override public void aplicarRendimento(){double r=saldo*0.01; saldo+=r; historico.add(new Transacao("Rendimento aplicado",r)); System.out.println("Rendimento R$ "+String.format("%.2f",r)+" aplicado!");}
        @Override public String toString(){return "Conta Poupança "+numeroConta+" - Titular: "+cliente.getNome();}
    }

    static class BancoService {
        private List<Conta> contas=new ArrayList<>(); private Scanner sc=new Scanner(System.in);
        public void criarConta(){System.out.print("\nNome do cliente: "); String nome=sc.nextLine(); System.out.print("CPF: "); String cpf=sc.nextLine(); Cliente c=new Cliente(nome,cpf); System.out.print("Tipo da conta (1-Corrente 2-Poupança): "); int t=sc.nextInt(); sc.nextLine(); String num="00"+(contas.size()+1); Conta conta=(t==1)? new ContaCorrente(c,num): new ContaPoupanca(c,num); contas.add(conta); System.out.println("Conta criada com sucesso! Nº "+num);}
        private Conta buscarConta(String numero){for(Conta c:contas){if(c.getNumeroConta().equals(numero)) return c;} return null;}
        public void depositar(){System.out.print("Número da conta: "); String n=sc.nextLine(); Conta c=buscarConta(n); if(c!=null){System.out.print("Valor do depósito: R$ "); double v=sc.nextDouble(); sc.nextLine(); c.depositar(v); System.out.println("Depósito realizado!");} else System.out.println("Conta não encontrada!");}
        public void sacar(){System.out.print("Número da conta: "); String n=sc.nextLine(); Conta c=buscarConta(n); if(c!=null){System.out.print("Valor do saque: R$ "); double v=sc.nextDouble(); sc.nextLine(); c.sacar(v);} else System.out.println("Conta não encontrada!");}
        public void transferirPix(){System.out.print("Conta origem: "); String o=sc.nextLine(); System.out.print("Conta destino: "); String d=sc.nextLine(); Conta c1=buscarConta(o); Conta c2=buscarConta(d); if(c1!=null && c2!=null){System.out.print("Valor PIX: R$ "); double v=sc.nextDouble(); sc.nextLine(); c1.transferir(c2,v); System.out.println("PIX realizado!");} else System.out.println("Conta não encontrada!");}
        public void aplicarRendimento(){System.out.print("Número da conta: "); String n=sc.nextLine(); Conta c=buscarConta(n); if(c!=null) c.aplicarRendimento(); else System.out.println("Conta não encontrada!");}
        public void extrato(){System.out.print("Número da conta: "); String n=sc.nextLine(); Conta c=buscarConta(n); if(c!=null) c.mostrarExtrato(); else System.out.println("Conta não encontrada!");}
    }

    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); BancoService banco=new BancoService(); int opcao;
        do{
            System.out.println("\n=== BANCO DIGITAL ===");
            System.out.println("1. Criar Conta");
            System.out.println("2. Depositar");
            System.out.println("3. Sacar");
            System.out.println("4. Transferir (PIX)");
            System.out.println("5. Aplicar Rendimento");
            System.out.println("6. Extrato");
            System.out.println("0. Sair");
            System.out.print("Escolha uma opção: ");
            opcao=sc.nextInt(); sc.nextLine();
            switch(opcao){
                case 1 -> banco.criarConta();
                case 2 -> banco.depositar();
                case 3 -> banco.sacar();
                case 4 -> banco.transferirPix();
                case 5 -> banco.aplicarRendimento();
                case 6 -> banco.extrato();
                case 0 -> System.out.println("Encerrando o sistema...");
                default -> System.out.println("Opção inválida!");
            }
        } while(opcao!=0);
        sc.close();
    }
}
