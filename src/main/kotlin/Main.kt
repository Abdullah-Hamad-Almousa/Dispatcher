package com.mysticbyte

import kotlinx.coroutines.*
import kotlin.concurrent.thread
import kotlin.system.measureTimeMillis
import java.util.concurrent.atomic.AtomicInteger

fun main() = runBlocking {
    println("=== The Kitchen: Cooking Steak & Potatoes ===\n")

    // (Threads - The Old Way)
    casualCuisine()

    // (Coroutines - Efficient)
    restaurantCuisine()

    // (Dispatchers - The Right Station)
    bistronomicCuisine()

    // (Parallelism - Cooking Together)
    gastronomicCuisine()

    // (Concurrency - Shared Resources)
    specialCuisine()

    println("\n=== Kitchen Closed ===")
}

// ----------------------------------------------------------------
// (Threads)
// ----------------------------------------------------------------
fun casualCuisine() {
    println("-- Casual Cuisine: Home Cooking (Threads) --")
    
    // One thread = (create).
    thread(start = true, name = "Cook-Thread") {
        println("${Thread.currentThread().name}: Starting to cook Steak...")
        cookSteak() // Heavy work
        println("${Thread.currentThread().name}: Steak is ready!")
    }
    
    println("Main: Waiting for the cook...")
    Thread.sleep(1000) 
}

// ----------------------------------------------------------------
// (Coroutines)
// ----------------------------------------------------------------
suspend fun restaurantCuisine() = coroutineScope {
    println("-- Restaurant Cuisine: Efficient Service (Coroutines) --")

    // launch: (doesn't block).
    val job = launch {
        println("Chef: Put Steak on grill (${Thread.currentThread().name})")
        delay(500) // (Suspended, not blocking a thread)
        println("Chef: Steak is ready!")
    }

    println("Manager: Taking other orders while steak cooks...")
    job.join() 
}

// ----------------------------------------------------------------
// (Dispatchers)
// ----------------------------------------------------------------
suspend fun bistronomicCuisine() = coroutineScope {
    println("-- Bistronomic Cuisine: Specialized Stations (Dispatchers) --")

    // Dispatchers.Default: The Heavy Station (CPU Intensive)
    launch(Dispatchers.Default) {
        println("Sous-Chef (Default): Chopping potatoes furiously on ${Thread.currentThread().name}")
        cookSteak() // Simulating heavy work
    }

    // Dispatchers.IO
    launch(Dispatchers.IO) {
        println("Grill-Master (IO): Watching the oven on ${Thread.currentThread().name}")
        delay(200) // (Network/DB/File)
    }
}

// ----------------------------------------------------------------
// (Parallelism)
// ----------------------------------------------------------------
suspend fun gastronomicCuisine() = coroutineScope {
    println("-- Gastronomic Cuisine: Perfect Timing (Parallelism) --")
    
    val time = measureTimeMillis {
        // async: Both at the same time
        val steakTask = async(Dispatchers.Default) {
            println("Station 1: Cooking Steak...")
            cookSteak()
            "Perfect Steak"
        }
        
        val potatoTask = async(Dispatchers.Default) {
            println("Station 2: Frying Potatoes...")
            cookSteak() // Reusing the heavy work function
            "Crispy Potatoes"
        }

        // Wait for both to finish
        val dish = "${steakTask.await()} with ${potatoTask.await()}"
        println("Served: $dish")
    }
    println("Total Preparation Time: ${time}ms")
}

// ----------------------------------------------------------------
// (Concurrency)
// ----------------------------------------------------------------
suspend fun specialCuisine() = coroutineScope {
    println("-- Special Cuisine: Shared Ingredients (Concurrency) --")
    
    var portionsOfSalt = 0
    val atomicSalt = AtomicInteger(0)

    val chefs = List(100) {
        launch(Dispatchers.Default) {
            repeat(1000) {
                portionsOfSalt++ // NOT ATOMICALLY INCREMENT (Race Condition)
                atomicSalt.incrementAndGet() // ATOMICALLY INCREMENT (Thread Safe)
            }
        }
    }
    
    chefs.joinAll()
    println("Messy Kitchen Salt Used: $portionsOfSalt (Expected 100,000)")
    println("Organized Kitchen Salt Used: ${atomicSalt.get()}")
}

// Helper function to simulate Cooking (CPU work)
fun cookSteak() {
    var result = 0.0
    for (i in 1..2_000_000) {
        result += Math.sqrt(i.toDouble())
    }
}
