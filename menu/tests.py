from decimal import Decimal
import allure
from django.test import TestCase
from django.urls import reverse
from rest_framework.test import APIClient
from menu.models import Category, Dish


@allure.epic("Сервис сети кофеен")
@allure.parent_suite("Бэкенд тесты (Django REST API & Unit)")
@allure.suite("Модули бизнес-логики")
@allure.feature("Категории меню")
class CategoryTests(TestCase):
    def setUp(self):
        self.category = Category.objects.create(
            name="Кофе", description="Классические напитки"
        )

    @allure.title("Строковое представление категории")
    def test_category_str(self):
        self.assertEqual(str(self.category), "Кофе")

    @allure.title("Подсчет общего числа позиций в категории")
    def test_dishes_count(self):
        Dish.objects.create(
            name="Американо", category=self.category,
            price=Decimal("180.00"), calories=15
        )
        Dish.objects.create(
            name="Капучино", category=self.category,
            price=Decimal("250.00"), calories=120
        )
        self.assertEqual(self.category.dishes_count, 2)

    @allure.title("Подсчет позиций для пустой категории (0)")
    def test_dishes_count_empty(self):
        self.assertEqual(self.category.dishes_count, 0)


@allure.epic("Сервис сети кофеен")
@allure.parent_suite("Бэкенд тесты")
@allure.suite("Модули бизнес-логики")
@allure.feature("Напитки и блюда")
class DishTests(TestCase):
    def setUp(self):
        self.category = Category.objects.create(name="Авторский кофе")
        self.dish = Dish.objects.create(
            name="Раф лавандовый", category=self.category,
            price=Decimal("300.00"), calories=250
        )

    @allure.title("Строковое представление напитка")
    def test_dish_str(self):
        self.assertEqual(str(self.dish), "Раф лавандовый")

    @allure.title("Расчет цены со скидкой 10%")
    def test_price_with_discount(self):
        self.assertEqual(self.dish.price_with_discount, 270.0)


@allure.epic("Сервис сети кофеен")
@allure.parent_suite("Бэкенд тесты (Django REST API & Unit)")
@allure.suite("API Эндпоинты")
@allure.feature("CRUD Категорий")
class CategoryApiTests(TestCase):
    def setUp(self):
        self.client = APIClient()
        self.category = Category.objects.create(name="Кофе", description="Горячие напитки")

    @allure.title("GET /api/categories/ — Получение списка категорий")
    def test_list_categories(self):
        response = self.client.get(reverse("category-list"))
        self.assertEqual(response.status_code, 200)
        self.assertEqual(len(response.data), 1)

    @allure.title("POST /api/categories/ — Создание категории")
    def test_create_category(self):
        data = {"name": "Десерты", "description": "Свежая выпечка"}
        response = self.client.post(reverse("category-list"), data, format="json")
        self.assertEqual(response.status_code, 201)
        self.assertEqual(Category.objects.get(pk=response.data["id"]).name, "Десерты")

    @allure.title("GET /api/categories/{id}/ — Получение одной категории")
    def test_retrieve_category(self):
        url = reverse("category-detail", kwargs={"pk": self.category.pk})
        response = self.client.get(url)
        self.assertEqual(response.status_code, 200)
        self.assertEqual(response.data["name"], "Кофе")

    @allure.title("PUT /api/categories/{id}/ — Полное обновление категории")
    def test_update_category(self):
        url = reverse("category-detail", kwargs={"pk": self.category.pk})
        data = {"name": "Чай", "description": "Листовой чай"}
        response = self.client.put(url, data, format="json")
        self.assertEqual(response.status_code, 200)
        self.assertEqual(Category.objects.get(pk=self.category.pk).name, "Чай")

    @allure.title("PATCH /api/categories/{id}/ — Частичное обновление категории")
    def test_partial_update_category(self):
        url = reverse("category-detail", kwargs={"pk": self.category.pk})
        response = self.client.patch(url, {"description": "Новое описание"}, format="json")
        self.assertEqual(response.status_code, 200)
        self.assertEqual(Category.objects.get(pk=self.category.pk).description, "Новое описание")

    @allure.title("DELETE /api/categories/{id}/ — Удаление категории")
    def test_delete_category(self):
        url = reverse("category-detail", kwargs={"pk": self.category.pk})
        response = self.client.delete(url)
        self.assertEqual(response.status_code, 204)
        self.assertFalse(Category.objects.filter(pk=self.category.pk).exists())


@allure.epic("Сервис сети кофеен")
@allure.parent_suite("Бэкенд тесты (Django REST API & Unit)")
@allure.suite("API Эндпоинты")
@allure.feature("CRUD Напитков и блюд")
class DishApiTests(TestCase):
    def setUp(self):
        self.client = APIClient()
        self.category = Category.objects.create(name="Кофе")
        self.dish = Dish.objects.create(
            name="Латте", category=self.category,
            price=Decimal("250.00"), calories=150
        )

    @allure.title("GET /api/dishes/ — Получение списка блюд")
    def test_list_dishes(self):
        response = self.client.get(reverse("dish-list"))
        self.assertEqual(response.status_code, 200)
        self.assertEqual(len(response.data), 1)

    @allure.title("POST /api/dishes/ — Создание напитка")
    def test_create_dish(self):
        data = {
            "name": "Эспрессо",
            "category": self.category.pk,
            "price": "150.00",
            "calories": 5,
            "is_available": True,
        }
        response = self.client.post(reverse("dish-list"), data, format="json")
        self.assertEqual(response.status_code, 201)
        self.assertEqual(Dish.objects.get(pk=response.data["id"]).name, "Эспрессо")

    @allure.title("GET /api/dishes/{id}/ — Получение одного напитка")
    def test_retrieve_dish(self):
        url = reverse("dish-detail", kwargs={"pk": self.dish.pk})
        response = self.client.get(url)
        self.assertEqual(response.status_code, 200)
        self.assertEqual(response.data["name"], "Латте")

    @allure.title("PUT /api/dishes/{id}/ — Полное обновление напитка")
    def test_update_dish(self):
        url = reverse("dish-detail", kwargs={"pk": self.dish.pk})
        data = {
            "name": "Флэт Уайт",
            "category": self.category.pk,
            "price": "280.00",
            "calories": 130,
            "is_available": True,
        }
        response = self.client.put(url, data, format="json")
        self.assertEqual(response.status_code, 200)
        self.assertEqual(Dish.objects.get(pk=self.dish.pk).name, "Флэт Уайт")

    @allure.title("PATCH /api/dishes/{id}/ — Частичное обновление напитка")
    def test_partial_update_dish(self):
        url = reverse("dish-detail", kwargs={"pk": self.dish.pk})
        response = self.client.patch(url, {"is_available": False}, format="json")
        self.assertEqual(response.status_code, 200)
        self.assertFalse(Dish.objects.get(pk=self.dish.pk).is_available)

    @allure.title("DELETE /api/dishes/{id}/ — Удаление напитка")
    def test_delete_dish(self):
        url = reverse("dish-detail", kwargs={"pk": self.dish.pk})
        response = self.client.delete(url)
        self.assertEqual(response.status_code, 204)
        self.assertFalse(Dish.objects.filter(pk=self.dish.pk).exists())
