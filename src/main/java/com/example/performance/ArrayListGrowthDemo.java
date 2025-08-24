package com.example.performance;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class ArrayListGrowthDemo {
    
    public static void main(String[] args) throws Exception {
        List<String> list = new ArrayList<>();
        
        System.out.println("=== Crescimento do ArrayList até 200 elementos ===\n");
        System.out.println("Elementos | Capacidade | Realocações | Cópias Total");
        System.out.println("----------|------------|-------------|-------------");
        
        int totalCopies = 0;
        int reallocations = 0;
        int previousCapacity = getCapacity(list);
        
        for (int i = 1; i <= 200; i++) {
            list.add("item" + i);
            int currentCapacity = getCapacity(list);
            
            // Detecta realocação
            if (currentCapacity > previousCapacity) {
                reallocations++;
                totalCopies += (i - 1); // Copia todos elementos anteriores
                
                System.out.printf("%8d  |  %8d  |     %8d |   %8d\n", 
                    i, currentCapacity, reallocations, totalCopies);
                previousCapacity = currentCapacity;
            }
        }
        
        System.out.printf("\n=== Resumo ===\n");
        System.out.printf("Elementos finais: %d\n", list.size());
        System.out.printf("Capacidade final: %d\n", getCapacity(list));
        System.out.printf("Espaço desperdiçado: %d\n", getCapacity(list) - list.size());
        System.out.printf("Total de realocações: %d\n", reallocations);
        System.out.printf("Total de elementos copiados: %d\n", totalCopies);
        
        // Comparação com capacidade inicial definida
        System.out.printf("\n=== Comparação ===\n");
        List<String> listWithCapacity = new ArrayList<>(200);
        System.out.printf("ArrayList(200) - Realocações: 0\n");
        System.out.printf("ArrayList(200) - Cópias: 0\n");
        System.out.printf("ArrayList(200) - Espaço desperdiçado: 0\n");
        
        System.out.printf("\n=== Economia ===\n");
        System.out.printf("Operações de cópia evitadas: %d\n", totalCopies);
        System.out.printf("Realocações evitadas: %d\n", reallocations);
    }
    
    // Método para acessar a capacidade interna do ArrayList via reflection
    private static int getCapacity(List<?> list) throws Exception {
        Field field = ArrayList.class.getDeclaredField("elementData");
        field.setAccessible(true);
        Object[] array = (Object[]) field.get(list);
        return array.length;
    }
}