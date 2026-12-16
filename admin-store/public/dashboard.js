

$(document).ready(function(){
    firebase.firestore().collection('HKSOrders').get().then((querySnapshot)=>{
        document.getElementById('ordersCount').innerHTML = querySnapshot.size;
    })
    firebase.firestore().collection('HKSProducts').get().then((querySnapshot)=>{
        document.getElementById('productCount').innerHTML = querySnapshot.size;
    })
})