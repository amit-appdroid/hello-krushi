var pagestatus = 0;
var lastVisible = null;
var originalcollection = [];
var serialNumber = 0;
var paginationIndex = 0;
var Query = firebase.firestore().collection('Reviews').orderBy('date', 'desc');

document.getElementById('NoProduct').classList.remove('d-none');
document.getElementById('reviewsCollection').classList.add('d-none');

function changetheType(tid, option) {
    console.log(document.getElementById(`ReviewType-${option}`).value)
    if (document.getElementById(`ReviewType-${option}`).value === 'shop') {
        document.getElementById(`shopurl-show-${option}`).classList.remove('d-none');
    } else {
        document.getElementById(`shopurl-show-${option}`).classList.add('d-none');
    }
}


function renderReviews() {
    serialNumber = 0;

    Query = firebase.firestore().collection('Reviews').orderBy('date', 'desc');

    Query.limit(10).get().then((querySnapshot) => {
        $("#reviewsData").empty('');
        lastVisible = querySnapshot.docs[querySnapshot.size - 1];
        return querySnapshot.docs.map((doc) => {
            return {
                docid: doc.id,
                srno: ++serialNumber,
                ...doc.data()
            }
        })
    }).then((temp) => {
        if (temp.length > 0) {
            document.getElementById('NoProduct').classList.add('d-none');
            document.getElementById('NoProduct').classList.remove('d-flex');
            document.getElementById('reviewsCollection').classList.remove('d-none');
            originalcollection[pagestatus] = temp;
            console.log(originalcollection);
            renderCards(originalcollection, pagestatus);
        } else {
            document.getElementById('NoProduct').classList.remove('d-none');
            document.getElementById('NoProduct').classList.add('d-flex');
            document.getElementById('reviewsCollection').classList.add('d-none');
        }
    })
}
renderReviews();

function renderCards(originalcollection, pagestatus) {
    originalcollection[pagestatus].forEach((data) => {
        $("#reviewsData").append(`
            <div class="col-12 col-sm-6 col-md-4 col-xl-4 col-lg-4 m-1" id="${data.docid}-review">
                <div class="card border-0 shadow-sm rounded-0 position-relative" style="width: 100%; height: 23rem;">
                    <img src="${data.ima}" class="card-img rounded-0" style="width: 100%; height: 200px; object-fit: cover; object-position: center;" alt="${data.farmerName}" />
                    <div class="card-body m-0 p-1">
                        <table class="table table-sm table-borderless" >
                            <tr>
                                <th>Name</th>
                                <td>${data.farmerName}</td>
                            </tr>
                            <tr>
                                <th>Location</th>
                                <td>${data.location}</td>
                            </tr>
                            <tr>
                                <th>Rating</th>
                                <td>${data.rating}</td>
                            </tr>
                        </table> 
                        <div class="mt-2 mb-2 line-desc-cut">${data.review}</div>
                    </div>
                    <div style="position: absolute; top: 10px; right: 10px;">
                        <button type="button" onclick="editCard('${data.docid}')" data-toggle="modal" data-target="#UpdateReview" class="btn border-0 p-1 m-1 shadow-sm rounded-2 btn-success">
                            <i class="fas fa-pen p-1"></i>
                        </button>
                        <button type="button" onclick="deleteCard('${data.docid}')"  class="btn border-0 p-1 m-1 shadow-sm rounded-2 btn-danger">
                            <i class="fas fa-trash p-1"></i>
                        </button>
                    </div>
                </div>
            </div>    
        `);
    })
}


function getMore() {
    if (pagestatus === paginationIndex) {
        paginationIndex++;
        pagestatus++;
        Query.startAfter(lastVisible).limit(10).get().then((querySnapshot) => {
            if (querySnapshot.size === 0) {
                document.getElementById('LoadMoreButton').disabled = false;
                swal("There is no data is available")
            }
            else {
                lastVisible = querySnapshot.docs[querySnapshot.size - 1];
                const tempcollection = querySnapshot.docs.map((doc) => {
                    return {
                        docid: doc.id,
                        srno: ++serialNumber,
                        ...doc.data()
                    }
                })
                originalcollection[pagestatus] = tempcollection;
                renderCards(originalcollection, pagestatus);
            }
        })
    }
}


function uploadImage(value, fieldId) {
    if (value === 'image-add') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById("image-add");
        const file = fileInput.files[0];
        if (file) {
            const contentType = file.type;
            document.getElementById(fieldId).src = 'https://i.gifer.com/origin/34/34338d26023e5515f6cc8969aa027bca.gif';
            if (contentType.startsWith("image/")) {
                const name = file.name;
                const metadata = {
                    contentType: contentType
                };

                const task = ref.child(`Reviews/` + name).put(file, metadata);

                task
                    .then(snapshot => snapshot.ref.getDownloadURL())
                    .then((url) => {
                        document.getElementById(fieldId).src = url;
                    })
                    .catch((error) => {
                        swal(error.message);
                    });
            } else {
                swal("Please upload a valid image or video file");
            }
        } else {
            swal("Please upload a ThumbNail file");
        }
    } else if (value === 'image-update') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById('image-update');
        const file = fileInput.files[0];
        if (file) {
            const contentType = file.type;
            document.getElementById(fieldId).src = 'https://i.gifer.com/origin/34/34338d26023e5515f6cc8969aa027bca.gif';
            if (contentType.startsWith("image/")) {
                const name = file.name;
                const metadata = {
                    contentType: contentType
                };

                const task = ref.child(`Reviews/` + name).put(file, metadata);

                task
                    .then(snapshot => snapshot.ref.getDownloadURL())
                    .then((url) => {
                        document.getElementById(fieldId).src = url;
                    })
                    .catch((error) => {
                        swal(error.message);
                    });
            } else {
                swal("Please upload a valid image or video file");
            }
        } else {
            swal("Please upload a ThumbNail file");
        }
    }
}


function deleteCard(docid) {
    console.log(docid);
    swal({
        title: "Are you sure?",
        text: "Do you want to Delete this data",
        icon: "warning",
        buttons: !0,
        dangerMode: !0
    }).then(n => {
        n && firebase.firestore().collection("Reviews").doc(docid).delete().then(function () {

            document.getElementById(`${docid}-review`).remove();
            swal("Successfull", "Document Deleted ", "success")
        }).catch(function (e) {
            console.error("Error removing document: ", e)
        })
    })
}


var reviewDocid = '';

function editCard(docid) {
    reviewDocid = docid;
    var ReviewType = document.getElementById('ReviewType-update');
    var ShopUrl = document.getElementById('shopurl-update');
    var farmerName = document.getElementById('farmerName-update');
    var description = document.getElementById('description-update');
    var namemarathi = document.getElementById('namemarathi-update');
    var descmarathi = document.getElementById('descriptionmarathi-update');
    var location = document.getElementById('location-update');
    var rating = document.getElementById('rating-update');
    var ratingpreview = document.getElementById('ratingpreview-update');

    firebase.firestore().collection('Reviews').doc(reviewDocid).get().then((doc) => {
        if (doc.exists) {
            ReviewType.value = doc.data().type;
            if (ReviewType.value === 'shop') {
                ShopUrl.value = doc.data().shopLink || '';
                changetheType('ReviewType-update', 'update')
            }
            farmerName.value = doc.data().farmerName;
            namemarathi.value = doc.data().marathiName;
            description.value = doc.data().review;
            descmarathi.value = doc.data().marathiReview;
            location.value = doc.data().location;
            rating.value = doc.data().rating;
            ratingpreview.src = doc.data().ima;
        } else {
            console.log("No such documents..");
        }
    })



}

function updateReview(buttonid) {
    var ReviewType = document.getElementById('ReviewType-update');
    var ShopUrl = document.getElementById('shopurl-update');
    var farmerName = document.getElementById('farmerName-update');
    var description = document.getElementById('description-update');
    var location = document.getElementById('location-update');
    var rating = document.getElementById('rating-update');
    var ratingpreview = document.getElementById('ratingpreview-update');
    var namemarathi = document.getElementById('namemarathi-update');
    var descmarathi = document.getElementById('descriptionmarathi-update');

    document.getElementById('type-error-upd').classList.add('d-none');
    document.getElementById('namemarathi-error-upd').classList.add('d-none');
    document.getElementById('name-error-upd').classList.add('d-none');
    document.getElementById('shopurl-error-upd').classList.add('d-none');
    document.getElementById('location-error-upd').classList.add('d-none');
    document.getElementById('desc-error-upd').classList.add('d-none');
    document.getElementById('descmarathi-error-upd').classList.add('d-none');
    document.getElementById('rating-error-upd').classList.add('d-none');
    document.getElementById('image-error-upd').classList.add('d-none');

    if (ReviewType.value === '') {
        document.getElementById('type-error-upd').classList.remove('d-none');
        return;
    }
    if (ReviewType.value === 'shop') {
        if (ShopUrl.value === '') {
            document.getElementById('shopurl-error-upd').classList.remove('d-none');
            return;
        }
    }
    if (namemarathi.value === '') {
        // swal("Please fill up something Name field");
        document.getElementById('namemarathi-error-upd').classList.remove('d-none');
        return;
    }
    if (farmerName.value === '') {
        // swal("Please fill up something Name field");
        document.getElementById('name-error-upd').classList.remove('d-none');
        return;
    }
    if (location.value === '') {
        // swal("Please fill up something location field");
        document.getElementById('location-error-upd').classList.remove('d-none');
        return;
    }
    if (rating.value === '') {
        // swal("Please fill up something rating field");
        document.getElementById('rating-error-upd').classList.remove('d-none');
        return;
    }
    if (description.value === '') {
        // swal("Please fill up something description field");
        document.getElementById('desc-error-upd').classList.remove('d-none');
        return;
    }
    if (descmarathi.value === '') {
        // swal("Please fill up something description field");
        document.getElementById('descmarathi-error-upd').classList.remove('d-none');
        return;
    }
    if (ratingpreview.src === 'https://www.pngall.com/wp-content/uploads/2/Upload-PNG-Free-Image.png' || ratingpreview.src === '') {
        // swal("Please upload review Image");
        document.getElementById('image-error-upd').classList.remove('d-none');
        return;
    }

    document.getElementById(buttonid).innerHTML = '<i class="fas fa-spinner fa-spin mx-1"></i>';


    firebase.firestore().collection('Reviews').doc(reviewDocid).update({
        farmerName: farmerName.value,
        ima: ratingpreview.src,
        shopLink: ShopUrl.value,
        location: location.value,
        rating: rating.value,
        marathiName: namemarathi.value,
        marathiReview: descmarathi.value,
        review: description.value,
        type: ReviewType.value,
    }).then(() => {

        $(`#${reviewDocid}-review`).html(` 
                <div class="card border-0 shadow-sm rounded-0 position-relative" style="width: 100%; height: 23rem;">
                    <img src="${ratingpreview.src}" class="card-img rounded-0" style="width: 100%; height: 200px; object-fit: cover; object-position: center;" alt="${farmerName.value}" />
                    <div class="card-body m-0 p-2">
                        <table class="table table-sm table-borderless" >
                            <tr>
                                <th>Name</th>
                                <td>${farmerName.value}</td>
                            </tr>
                            <tr>
                                <th>Location</th>
                                <td>${location.value}</td>
                            </tr>
                            <tr>
                                <th>Rating</th>
                                <td>${rating.value}</td>
                            </tr>
                        </table> 
                        <div class="mt-2 mb-2 line-desc-cut">${description.value}</div>
                    </div>
                    <div style="position: absolute; top: 10px; right: 10px;">
                        <button type="button" onclick="editCard('${reviewDocid}')" data-toggle="modal" data-target="#UpdateReview" class="btn border-0 p-1 m-1 shadow-sm rounded-2 btn-success">
                            <i class="fas fa-pen p-1"></i>
                        </button>
                        <button type="button" onclick="deleteCard('${reviewDocid}')" class="btn border-0 p-1 m-1 shadow-sm rounded-2 btn-danger">
                            <i class="fas fa-trash p-1"></i>
                        </button>
                    </div>
                </div> 
        `);
        swal("successfully..", "Review Updated Successfully", 'success').then(() => {
            document.getElementById(buttonid).innerHTML = 'Update';
            $("#UpdateReview").modal('hide');
            farmerName.value = '';
            ratingpreview.src = 'https://www.pngall.com/wp-content/uploads/2/Upload-PNG-Free-Image.png';
            location.value = '';
            rating.value = '';
            descmarathi.value = '';
            namemarathi.value = '';
            ReviewType.value = '';
            description.value = '';
            document.getElementById('shopurl-show-update').classList.add('d-none');
        })
    }).catch((error) => {
        document.getElementById(buttonid).innerHTML = 'Update';
        console.error(error.message);
    })

}



function createReview(buttonid) {
    var ReviewType = document.getElementById('ReviewType-add');
    var ShopUrl = document.getElementById('shopurl-add');
    var namemarathi = document.getElementById('namemarathi-add');
    var farmerName = document.getElementById('farmerName-add');
    var description = document.getElementById('description-add');
    var descmarathi = document.getElementById('descriptionmarathi-add');
    var location = document.getElementById('location-add');
    var rating = document.getElementById('rating-add');
    var ratingpreview = document.getElementById('ratingpreview-add');


    document.getElementById('type-error').classList.add('d-none');
    document.getElementById('name-error').classList.add('d-none');
    document.getElementById('namemarathi-error').classList.add('d-none');
    document.getElementById('shopurl-error').classList.add('d-none');
    document.getElementById('location-error').classList.add('d-none');
    document.getElementById('descmarathi-error').classList.add('d-none');
    document.getElementById('desc-error').classList.add('d-none');
    document.getElementById('rating-error').classList.add('d-none');
    document.getElementById('image-error').classList.add('d-none');


    if (ReviewType.value === '') {
        document.getElementById('type-error').classList.remove('d-none');
        return;
    }
    if (ReviewType.value === 'shop') {
        if (ShopUrl.value === '') {
            document.getElementById('shopurl-error').classList.remove('d-none');
            return;
        }
    }
    if (farmerName.value === '') {
        // swal("Please fill up something Name field");
        document.getElementById('name-error').classList.remove('d-none');
        return;
    }
    if (namemarathi.value === '') {
        // swal("Please fill up something Name field");
        document.getElementById('namemarathi-error').classList.remove('d-none');
        return;
    }
    if (location.value === '') {
        // swal("Please fill up something location field");
        document.getElementById('location-error').classList.remove('d-none');
        return;
    }
    if (rating.value === '') {
        // swal("Please fill up something rating field");
        document.getElementById('rating-error').classList.remove('d-none');
        return;
    }
    if (description.value === '') {
        // swal("Please fill up something description field");
        document.getElementById('desc-error').classList.remove('d-none');
        return;
    }
    if (descmarathi.value === '') {
        // swal("Please fill up something description field");
        document.getElementById('descmarathi-error').classList.remove('d-none');
        return;
    }
    if (ratingpreview.src === 'https://www.pngall.com/wp-content/uploads/2/Upload-PNG-Free-Image.png' || ratingpreview.src === '') {
        // swal("Please upload review Image");
        document.getElementById('image-error').classList.remove('d-none');
        return;
    }

    document.getElementById(buttonid).innerHTML = '<i class="fas fa-spinner fa-spin mx-1"></i>';


    firebase.firestore().collection('Reviews').add({
        date: firebase.firestore.Timestamp.fromDate(new Date()),
        farmerName: farmerName.value,
        ima: ratingpreview.src,
        shopLink: ShopUrl.value,
        marathiName: namemarathi.value,
        marathiReview: descmarathi.value,
        location: location.value,
        rating: rating.value,
        review: description.value,
        type: ReviewType.value,
    }).then(() => {
        document.getElementById(buttonid).innerHTML = 'Create';
        swal("successfully..", "Review Added Successfully", 'success').then(() => {
            $("#AddReview").modal('hide');
            farmerName.value = '';
            ratingpreview.src = 'https://www.pngall.com/wp-content/uploads/2/Upload-PNG-Free-Image.png';
            location.value = '';
            rating.value = '';
            ShopUrl.value = ''
            ReviewType.value = '';
            namemarathi.value = '';
            descmarathi.value = '';
            description.value = '';
            document.getElementById('shopurl-show-add').classList.add('d-none');
            document.location.reload();
        })
    }).catch((error) => {
        document.getElementById(buttonid).innerHTML = 'Create';
        console.error(error.message);
    })

}

document.getElementById('rating-add').addEventListener('input', function () {
    const inputField = this;
    const errorDiv = document.getElementById('rating-error');
    const value = parseFloat(inputField.value);

    if (value < 0 || value > 5) {
        inputField.value = '';
        errorDiv.classList.add('d-none');
    } else {
        errorDiv.classList.remove('d-none');
    }
});


document.getElementById('rating-update').addEventListener('input', function () {
    const inputField = this;
    const errorDiv = document.getElementById('rating-error-upd');
    const value = parseFloat(inputField.value);

    if (value < 0 || value > 5) {
        inputField.value = '';
        errorDiv.classList.add('d-none');
    } else {
        errorDiv.classList.remove('d-none');
    }
});