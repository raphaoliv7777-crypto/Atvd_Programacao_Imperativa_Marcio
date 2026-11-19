import java.util.Scanner;

public class Main {
    public static final int TAM_CONTAS = 50;
    public static final int TAM_OP = 1000;
    public static Scanner input = new Scanner(System.in);

    public static class Conta {
        int id;
        String cliente;
        double saldo;
        double limite;
    }

    public static class Operacao {
        int id;
        int idConta;
        char tipo;
        double valor;
    }

    public static void main(String[] args) {
        Conta[] contas = new Conta[TAM_CONTAS];
        int tamContas = 0;

        Operacao[] operacoes = new Operacao[TAM_OP];
        int tamOp = 0;

        int opcao;
        do {
            System.out.println("\n1 - Cadastrar conta");
            System.out.println("2 - Ordenar contas por cliente");
            System.out.println("3 - Buscar cliente");
            System.out.println("4 - Cadastrar operacao");
            System.out.println("5 - Extrato");
            System.out.println("0 - Sair");
            System.out.print("Opcao: ");
            opcao = input.nextInt();

            if (opcao == 1) {
                tamContas = cadastrarConta(contas, tamContas);
            } else if (opcao == 2) {
                tamContas = insertionSortCliente(contas, tamContas);
                System.out.println("Contas ordenadas.");
            } else if (opcao == 3) {
                input.nextLine();
                System.out.print("Nome do cliente: ");
                String nome = input.nextLine();
                int pos = buscaBinariaCliente(contas, tamContas, nome);
                if (pos != -1) {
                    System.out.println("Conta encontrada na posicao " + pos + " (ID: " + contas[pos].id + ")");
                } else {
                    System.out.println("Cliente nao encontrado.");
                }
            } else if (opcao == 4) {
                if (tamOp < TAM_OP) {
                    Operacao op = new Operacao();
                    System.out.print("ID da operacao: ");
                    op.id = input.nextInt();
                    System.out.print("ID da conta: ");
                    op.idConta = input.nextInt();
                    System.out.print("Tipo (D, S, T): ");
                    op.tipo = input.next().charAt(0);
                    System.out.print("Valor: ");
                    op.valor = input.nextDouble();
                    operacoes[tamOp] = op;
                    tamOp++;
                } else {
                    System.out.println("Limite de operacoes atingido.");
                }
            } else if (opcao == 5) {
                extrato(contas, tamContas, operacoes, tamOp);
            }
        } while (opcao != 0);
    }

    public static int buscaId(Conta[] v, int tam, int x) {
        for (int i = 0; i < tam; i++) {
            if (v[i].id == x) {
                return i;
            }
        }
        return -1;
    }

    public static double lerPositivo(String msg) {
        double val;
        System.out.print(msg);
        val = input.nextDouble();
        while (val < 0) {
            System.out.print("Valor invalido. Digite novamente: ");
            val = input.nextDouble();
        }
        return val;
    }

    public static String formatarValor(double val) {
        if (val < 0) {
            return String.format("%.2fD", val * -1);
        } else {
            return String.format("%.2fC", val);
        }
    }

    public static String tipoOperacao(char tipo) {
        if (tipo == 'D' || tipo == 'd') {
            return "Deposito";
        } else if (tipo == 'S' || tipo == 's') {
            return "Saque";
        } else if (tipo == 'T' || tipo == 't') {
            return "Transferencia";
        }
        return "";
    }

    public static int cadastrarConta(Conta[] v, int tam) {
        if (tam >= TAM_CONTAS) {
            System.out.println("Vetor cheio.");
            return tam;
        }

        System.out.print("ID da conta: ");
        int id = input.nextInt();
        while (buscaId(v, tam, id) != -1) {
            System.out.print("ID ja existe. Digite outro: ");
            id = input.nextInt();
        }

        input.nextLine();
        System.out.print("Nome do cliente: ");
        String nome = input.nextLine();

        double saldo = lerPositivo("Saldo: ");
        double limite = lerPositivo("Limite: ");

        Conta c = new Conta();
        c.id = id;
        c.cliente = nome;
        c.saldo = saldo;
        c.limite = limite;

        v[tam] = c;
        return tam + 1;
    }

    public static int buscaBinariaCliente(Conta[] v, int tam, String x) {
        int ini = 0;
        int fim = tam - 1;
        int meio;

        while (ini <= fim) {
            meio = (ini + fim) / 2;
            int cmp = v[meio].cliente.compareToIgnoreCase(x);

            if (cmp == 0) {
                return meio;
            } else if (cmp < 0) {
                ini = meio + 1;
            } else {
                fim = meio - 1;
            }
        }
        return -1;
    }

    public static int insertionSortCliente(Conta[] v, int tam) {
        for (int i = 1; i < tam; i++) {
            Conta aux = v[i];
            int j = i - 1;

            while (j >= 0 && v[j].cliente.compareToIgnoreCase(aux.cliente) > 0) {
                v[j + 1] = v[j];
                j--;
            }
            v[j + 1] = aux;
        }
        return tam;
    }

    public static int filtraOperacoes(Operacao[] vOp, int tamOp, Operacao[] vOpFiltrado, int x) {
        int qtd = 0;
        for (int i = 0; i < tamOp; i++) {
            if (vOp[i].idConta == x) {
                vOpFiltrado[qtd] = vOp[i];
                qtd++;
            }
        }
        return qtd;
    }

    public static void extrato(Conta[] vContas, int tamConta, Operacao[] vOp, int tamOp) {
        System.out.print("Digite o ID da conta: ");
        int id = input.nextInt();

        int pos = buscaId(vContas, tamConta, id);
        if (pos == -1) {
            System.out.println("Conta nao encontrada.");
            return;
        }

        Operacao[] vOpFiltrado = new Operacao[TAM_OP];
        int tamFiltrado = filtraOperacoes(vOp, tamOp, vOpFiltrado, id);

        int inicio = 0;
        if (tamFiltrado > 5) {
            inicio = tamFiltrado - 5;
        }

        double saldo = 0;
        for (int i = 0; i < inicio; i++) {
            saldo += vOpFiltrado[i].valor;
        }

        System.out.println("CONTA N." + vContas[pos].id);
        System.out.println("CLIENTE: " + vContas[pos].cliente);
        System.out.println("ID | OPERACAO | VALOR | SALDO");
        System.out.println("Saldo Anterior: " + formatarValor(saldo));

        for (int i = inicio; i < tamFiltrado; i++) {
            saldo += vOpFiltrado[i].valor;
            System.out.println(
                vOpFiltrado[i].id + " | " +
                tipoOperacao(vOpFiltrado[i].tipo) + " | " +
                formatarValor(vOpFiltrado[i].valor) + " | " +
                formatarValor(saldo)
            );
        }

        System.out.println("Saldo Atual: " + formatarValor(saldo));
    }
}