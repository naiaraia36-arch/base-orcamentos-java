package orcamentador;

public class MaoDeObra {
    private int horasPorDia;
    private int diasPorSemana;
    private int duracaoDias;
    private double valorPorHora;

    public MaoDeObra(int horasPorDia, int diasPorSemana, int duracaoDias, double valorPorHora) {
        this.horasPorDia = horasPorDia;
        this.diasPorSemana = diasPorSemana;
        this.duracaoDias = duracaoDias;
        this.valorPorHora = valorPorHora;
    }

    public double calcularCustoTotal() {
        int horasTotais = horasPorDia * duracaoDias;
        return horasTotais * valorPorHora;
    }

    public String calcularResumo() {
        int horasTotais = horasPorDia * duracaoDias;
        return "Resumo da Mão de Obra: " +
                horasTotais + " horas, valor total € " + calcularCustoTotal();
    }
}
