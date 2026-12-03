package com.example.p10

import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlin.test.*

class ApplicationTest {

    @Test
    fun testRoot() = testApplication {
        application {
            module()
        }
        val response = client.get("/")
        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals("Hello, Ktor!", response.bodyAsText())
    }

    @Test
    fun ambilSemuaResep() = testApplication {
        application { module() }
        val response = client.get("/resep")
        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().contains("Nasi Goreng Telur"))
    }

    @Test
    fun resepYangTidakAdaMenghasilkan404() = testApplication {
        application { module() }
        assertEquals(HttpStatusCode.NotFound, client.get("/resep/999").status)
    }

    @Test
    fun tambahResepMenghasilkan201DanStatusDiajukan() = testApplication {
        application { module() }
        val response = client.post("/resep") {
            contentType(ContentType.Application.Json)
            setBody(
                """{"nama":"Telur Ceplok","deskripsi":"Cepat","bahan":["Telur"],"langkah":["Ceplok"],""" +
                    """"waktuMasakMenit":5,"estimasiBiaya":3000,"porsi":1,"alatMasak":"Teflon","kategoriId":1}"""
            )
        }
        assertEquals(HttpStatusCode.Created, response.status)
        assertTrue(response.bodyAsText().contains("\"status\":\"Diajukan\""))
    }

    @Test
    fun ubahStatusResep() = testApplication {
        application { module() }
        val response = client.put("/resep/1/status") {
            contentType(ContentType.Application.Json)
            setBody("""{"status":"Disetujui"}""")
        }
        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().contains("\"status\":\"Disetujui\""))
    }
}
