

firebase.auth().onAuthStateChanged(function (a) {

    a && (window.location.href = "./dashboard.html")
});


function clickLoginPage(id) {
    console.log(id);

    var username = document.getElementById('yourUsername');
    var password = document.getElementById('yourPassword');

    if (username.value !== '' && password.value !== '') {

        document.getElementById(id).innerHTML = '<i class="fas fa-spinner fa-spin fa-lg mx-2"></i> Login';

        firebase.auth().signInWithEmailAndPassword(username.value, password.value).then(function () {
            document.getElementById(id).innerHTML = '<i class="fa-solid fa-right-to-bracket mx-2"></i> Login';
        }).then(() => {
            document.getElementById("yourUsername").value = "";
            document.getElementById("yourPassword").value = "",
                window.location.href = "./dashboard.html";
        })

    } else {
        document.getElementById(id).innerHTML = '<i class="fa-solid fa-right-to-bracket mx-2"></i> Login';
        if (password.value === '') {
            swal('Please enter user password');
        }
        if (username.value === '') {
            swal('Please enter user email');
        }
    }
    // window.location.href = './messages.html';
} 