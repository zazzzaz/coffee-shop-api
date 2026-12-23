from rest_framework import serializers
from .models import Category, Dish


class CategorySerializer(serializers.ModelSerializer):
    dishes_count = serializers.IntegerField(read_only=True)

    class Meta:
        model = Category
        fields = ["id", "name", "description", "dishes_count"]


class DishSerializer(serializers.ModelSerializer):
    price_with_discount = serializers.FloatField(read_only=True)

    class Meta:
        model = Dish
        fields = [
            "id",
            "name",
            "category",
            "price",
            "price_with_discount",
            "calories",
            "is_available",
        ]
