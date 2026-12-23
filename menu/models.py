from django.db import models


class Category(models.Model):
    name = models.CharField(max_length=100, verbose_name="Название категории")
    description = models.TextField(blank=True, verbose_name="Описание")

    def __str__(self):
        return self.name

    @property
    def dishes_count(self):
        return self.dishes.count()


class Dish(models.Model):
    name = models.CharField(max_length=100, verbose_name="Название напитка/блюда")
    category = models.ForeignKey(
        Category,
        on_delete=models.CASCADE,
        related_name="dishes",
        verbose_name="Категория",
    )
    price = models.DecimalField(max_digits=8, decimal_places=2, verbose_name="Цена (руб.)")
    calories = models.PositiveIntegerField(default=0, verbose_name="Калорийность (ккал)")
    is_available = models.BooleanField(default=True, verbose_name="В наличии")

    def __str__(self):
        return self.name

    @property
    def price_with_discount(self):
        """Цена со скидкой 10% для постоянных гостей"""
        return round(float(self.price) * 0.9, 2)
