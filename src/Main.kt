class Carro(
    var marca: String,
    var velocidade: Int,
    var aceleracao: Int,
    var freio: Int,
    var tanque: Int,
    var consumo: Int,
    var resistencia: Int,
    var piloto: Piloto
) {
    var tempoTotal = 0
    var ultimoTempoVolta = 0

    fun acelerar() {
        velocidade = (velocidade + aceleracao).coerceAtMost(200)
    }

    fun frear() {
        velocidade = (velocidade - freio).coerceAtLeast(0)
    }

    fun andar(clima: String) {
        if (tanque <= 0 || resistencia <= 0) {
            tempoTotal += 999
            return
        }

        val efeitoClima = when (clima) {
            "Chuva" -> -10
            "Nublado" -> -5
            else -> 0
        }

        val desempenho = velocidade +
                piloto.habilidade +
                (resistencia / 5) +
                (-10..10).random() +
                efeitoClima -
                consumo

        val tempoBase = 100
        var tempoVolta = if (desempenho > 0) tempoBase - (desempenho / 2) else tempoBase + 20

        val variacao = tempoBase / 15
        tempoVolta += (0..variacao).random()

        if (tempoVolta <= ultimoTempoVolta) {
            tempoVolta = ultimoTempoVolta + (1..variacao).random()
        }

        ultimoTempoVolta = tempoVolta
        tempoTotal += tempoVolta

        tanque = (tanque - consumo).coerceAtLeast(0)
        resistencia = (resistencia - 5).coerceAtLeast(0)
    }
}

class Piloto(
    val nome: String,
    val idade: Int,
    val habilidade: Int
)

class Pista(
    val nome: String,
    val carros: List<Carro>,
    val voltas: Int,
    val clima: String
) {

    fun iniciarCorrida() {
        println("Corrida em $nome (Clima: $clima)")

        repeat(voltas) { volta ->
            println("\nVolta ${volta + 1}")

            for (carro in carros) {
                if (carro.tanque > 0 && carro.resistencia > 0) {
                    carro.acelerar()
                    carro.andar(clima)
                } else {
                    carro.frear()
                    carro.tempoTotal += 999
                }

                println("${carro.piloto.nome} - ${carro.tempoTotal}s")
            }
        }

        println("\nRESULTADO FINAL:")
        carros.sortedBy { it.tempoTotal }
            .forEachIndexed { i, c ->
                println("${i + 1}º - ${c.piloto.nome} (${c.marca}) - ${c.tempoTotal}s")
            }
    }
}

fun main() {
    val carros = listOf(
        Carro("Ferrari", 0, 20, 10, 100, 5, 80, Piloto("Bernardo", 18, 80)),
        Carro("McLaren", 0, 18, 12, 100, 6, 85, Piloto("Futura Namorada", 17, 70))
    )

    Pista("Interlagos", carros, 5, "Sol").iniciarCorrida()
}