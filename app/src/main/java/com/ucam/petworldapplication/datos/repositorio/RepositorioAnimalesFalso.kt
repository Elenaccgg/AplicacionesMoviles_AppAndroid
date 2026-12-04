package com.ucam.petworldapplication.datos.repositorio

import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.datos.modelo.Protectora
import com.ucam.petworldapplication.datos.modelo.Sexo
import com.ucam.petworldapplication.datos.modelo.Tamano
import javax.inject.Inject

/**
 * Implementación con datos escritos en el código, para trabajar sin esperar a Firebase.
 * Son datos reales de docs/datos (mismos ids). Cubre los casos que hay que probar:
 * varios animales destacados disponibles de distintas protectoras, uno no disponible y una protectora vacía.
 *
 * @Inject constructor() permite que Hilt sepa crear esta clase.
 */
class RepositorioAnimalesFalso @Inject constructor() : RepositorioAnimales
{
    private val protectoras = listOf(
        Protectora(
            id = "protectora-01",
            nombre = "Huellas de Murcia",
            direccion = "Calle de la Fuensanta 12, 30003 Murcia",
            latitud = 37.9922,
            longitud = -1.1307,
            telefono = "968000001",
            email = "contacto@huellasdemurcia.example",
            horario = "Lunes a sábado, de 10:00 a 14:00 y de 17:00 a 20:00"
        ),
        Protectora(
            id = "protectora-02",
            nombre = "Patitas del Puerto",
            direccion = "Avenida del Puerto 45, 30201 Cartagena",
            latitud = 37.6257,
            longitud = -0.9966,
            telefono = "968000002",
            email = "info@patitasdelpuerto.example",
            horario = "Martes a domingo, de 11:00 a 14:00 y de 16:30 a 19:30"
        ),
        Protectora(
            id = "protectora-03",
            nombre = "Refugio Sierra Espuña",
            direccion = "Camino de la Ermita 7, 30800 Lorca",
            latitud = 37.6712,
            longitud = -1.7017,
            telefono = "968000003",
            email = "hola@refugiosierraespuna.example",
            horario = "Viernes a domingo, de 10:00 a 13:30 y de 16:00 a 19:00"
        ),
        Protectora(
            id = "protectora-04",
            nombre = "Segunda Oportunidad",
            direccion = "Calle del Río Segura 3, 30500 Molina de Segura",
            latitud = 38.054,
            longitud = -1.2098,
            telefono = "968000004",
            email = "adopta@segundaoportunidad.example",
            horario = "Lunes a viernes, de 9:30 a 13:30 y de 17:00 a 19:30"
        )
    )

    private val animales = listOf(
        Animal(
            id = "animal-01",
            nombre = "Bruno",
            especie = Especie.PERRO,
            raza = "Labrador retriever",
            edadMeses = 36,
            tamano = Tamano.GRANDE,
            sexo = Sexo.MACHO,
            descripcion = "Labrador sociable que fue encontrado vagando cerca de una carretera. Le encanta el agua y los paseos largos.",
            caracter = "Cariñoso, juguetón y muy sociable",
            estadoSalud = "Vacunado, desparasitado y con microchip",
            fotos = listOf("https://images.unsplash.com/photo-1552053831-71594a27632d?w=800&q=80&auto=format&fit=crop"),
            idProtectora = "protectora-01",
            disponible = true,
            destacado = true
        ),
        Animal(
            id = "animal-11",
            nombre = "Salem",
            especie = Especie.GATO,
            raza = "Europeo blanco y negro",
            edadMeses = 30,
            tamano = Tamano.MEDIANO,
            sexo = Sexo.MACHO,
            descripcion = "Gato de buen tamaño al que le gusta estar siempre cerca de las personas.",
            caracter = "Sociable, tranquilo y mimoso",
            estadoSalud = "Vacunado, esterilizado y con microchip",
            fotos = listOf("https://images.unsplash.com/photo-1498100152307-ce63fd6c5424?w=800&q=80&auto=format&fit=crop"),
            idProtectora = "protectora-02",
            disponible = true,
            destacado = true
        ),
        Animal(
            id = "animal-16",
            nombre = "Tigre",
            especie = Especie.GATO,
            raza = "Atigrado marrón",
            edadMeses = 3,
            tamano = Tamano.PEQUENO,
            sexo = Sexo.MACHO,
            descripcion = "Gatito de tres meses encontrado en un patio. Busca familia que le dé mucho cariño.",
            caracter = "Juguetón y lleno de energía",
            estadoSalud = "Primera vacuna puesta",
            fotos = listOf("https://images.unsplash.com/photo-1583795128727-6ec3642408f8?w=800&q=80&auto=format&fit=crop"),
            idProtectora = "protectora-03",
            disponible = true,
            destacado = true
        ),
        Animal(
            id = "animal-05",
            nombre = "Thor",
            especie = Especie.PERRO,
            raza = "Border collie",
            edadMeses = 48,
            tamano = Tamano.MEDIANO,
            sexo = Sexo.MACHO,
            descripcion = "Perro inteligente que necesita mucha actividad y tareas que le estimulen.",
            caracter = "Enérgico, leal y muy listo",
            estadoSalud = "Vacunado, esterilizado y con microchip",
            fotos = listOf("https://images.unsplash.com/photo-1517849845537-4d257902454a?w=800&q=80&auto=format&fit=crop"),
            idProtectora = "protectora-01",
            disponible = true,
            destacado = false
        ),
        Animal(
            id = "animal-09",
            nombre = "Greta",
            especie = Especie.PERRO,
            raza = "Weimaraner",
            edadMeses = 72,
            tamano = Tamano.GRANDE,
            sexo = Sexo.HEMBRA,
            descripcion = "Perra elegante y atlética. Ya tiene una solicitud de adopción en curso.",
            caracter = "Equilibrada, fiel y activa",
            estadoSalud = "Vacunada, esterilizada y con microchip",
            fotos = listOf("https://images.unsplash.com/photo-1566710582818-d673dc761201?w=800&q=80&auto=format&fit=crop"),
            idProtectora = "protectora-01",
            disponible = false,
            destacado = false
        )
    )

    override suspend fun obtenerProtectoras(): Result<List<Protectora>> =
        Result.success(protectoras)

    override suspend fun obtenerProtectora(idProtectora: String): Result<Protectora> {
        val protectora = protectoras.firstOrNull { it.id == idProtectora }
        return if (protectora != null) {
            Result.success(protectora)
        } else {
            Result.failure(NoSuchElementException("No existe la protectora $idProtectora"))
        }
    }

    override suspend fun obtenerAnimalesDeProtectora(idProtectora: String): Result<List<Animal>> =
        Result.success(animales.filter { it.idProtectora == idProtectora && it.disponible })

    override suspend fun obtenerAnimal(idAnimal: String): Result<Animal> {
        val animal = animales.firstOrNull { it.id == idAnimal }
        return if (animal != null) {
            Result.success(animal)
        } else {
            Result.failure(NoSuchElementException("No existe el animal $idAnimal"))
        }
    }

    override suspend fun obtenerAnimalesDestacados(): Result<List<Animal>> =
        Result.success(animales.filter { it.destacado && it.disponible })
}
