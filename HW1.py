import numpy as np

# 1.    Створіть двовимірний масив 3x3 з випадкових цілих чисел від 1 до 100.
arr = np.random.randint(1, 101, size=(3, 3))
print("Масив:\n", arr)

# 2.    Обчисліть суму всіх елементів масиву.
total_sum = np.sum(arr)
print("\nСума: ", total_sum)

# 3.    Знайдіть максимальне та мінімальне значення в масиві, а також їхні індекси. 
max_index = np.argmax(arr)
min_index = np.argmin(arr)

print("\nМаксимальне значення:", arr.flat[max_index])
print("Мінімальне значення:", arr.flat[min_index])

print("Індекс максимального значення:", max_index)
print("Індекс мінімального значення:", min_index)

# 4.    Відсортуйте масив по кожному рядку.
sorted_arr = np.sort(arr)
print("\nВідсортований масив:\n", sorted_arr)
